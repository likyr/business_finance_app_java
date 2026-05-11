package by.bsuir.financeapp.service;

import by.bsuir.financeapp.config.JwtProperties;
import by.bsuir.financeapp.entity.OrganisationEntity;
import by.bsuir.financeapp.entity.RefreshTokenEntity;
import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.OrganisationRepository;
import by.bsuir.financeapp.repo.RefreshTokenRepository;
import by.bsuir.financeapp.repo.UserRepository;
import by.bsuir.financeapp.security.GoogleIdTokenVerifierService;
import by.bsuir.financeapp.security.JwtService;
import by.bsuir.financeapp.security.RoleMapping;
import by.bsuir.financeapp.security.TokenHasher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

import static by.bsuir.financeapp.dto.UserDtos.AuthRequest;
import static by.bsuir.financeapp.dto.UserDtos.AuthResponse;
import static by.bsuir.financeapp.dto.UserDtos.GoogleAuthRequest;
import static by.bsuir.financeapp.dto.UserDtos.UserResponse;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final GoogleIdTokenVerifierService googleIdTokenVerifierService;

    public AuthService(
            UserRepository userRepository,
            OrganisationRepository organisationRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            GoogleIdTokenVerifierService googleIdTokenVerifierService
    ) {
        this.userRepository = userRepository;
        this.organisationRepository = organisationRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.googleIdTokenVerifierService = googleIdTokenVerifierService;
    }

    @Transactional
    public ResponseEntity<AuthResponse> register(AuthRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email уже зарегистрирован");
        });

        UserEntity user = createNewUserWithOrganisation(request.email(), passwordEncoder.encode(request.password()));

        AuthResponse body = buildAuthResponse(user);
        return ResponseEntity.created(URI.create("/api/users/" + user.getId())).body(body);
    }

    @Transactional
    public ResponseEntity<AuthResponse> loginWithGoogle(GoogleAuthRequest request) {
        String email = googleIdTokenVerifierService.verifyAndGetEmail(request.idToken());
        UserEntity user = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> createNewUserWithOrganisation(email, randomEncodedPassword()));
        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @Transactional
    public ResponseEntity<AuthResponse> login(AuthRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Неверный email или пароль"));
        verifyPasswordAndRehashIfLegacy(user, request.password());
        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @Transactional
    public ResponseEntity<AuthResponse> refresh(by.bsuir.financeapp.dto.UserDtos.RefreshRequest request) {
        if (request.refreshToken() == null || request.refreshToken().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не передан refresh token");
        }
        String hash = TokenHasher.sha256Hex(request.refreshToken());
        RefreshTokenEntity row = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Недействительный refresh token"));
        if (row.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(row);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Срок действия refresh token истёк");
        }
        UserEntity user = userRepository.findById(row.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
        refreshTokenRepository.delete(row);
        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @Transactional
    public void logout(Integer userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<UserResponse> me(Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        return ResponseEntity.ok(new UserResponse(user.getId(), user.getEmail(), user.getRole()));
    }

    private UserEntity createNewUserWithOrganisation(String email, String encodedPassword) {
        OrganisationEntity organisation = new OrganisationEntity();
        organisation.setName("Организация");
        organisation.setUnp("123456789");
        organisation.setNumberOfEmployees(0);
        organisation = organisationRepository.save(organisation);

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setRole("User");
        user.setOrganisationId(organisation.getId());
        return userRepository.save(user);
    }

    private String randomEncodedPassword() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return passwordEncoder.encode(raw);
    }

    private void verifyPasswordAndRehashIfLegacy(UserEntity user, String rawPassword) {
        String stored = user.getPassword();
        if (passwordEncoder.matches(rawPassword, stored)) {
            return;
        }
        boolean looksBcrypt = stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"));
        if (!looksBcrypt && stored != null && stored.equals(rawPassword)) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            return;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Неверный email или пароль");
    }

    private AuthResponse buildAuthResponse(UserEntity user) {
        String springRole = RoleMapping.toSpringRole(user.getRole());
        String access = jwtService.createAccessToken(user.getId(), user.getEmail(), springRole);
        String refreshRaw = issueAndStoreRefresh(user.getId());
        UserResponse userResponse = new UserResponse(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(access, refreshRaw, userResponse);
    }

    private String issueAndStoreRefresh(Integer userId) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setUserId(userId);
        entity.setTokenHash(TokenHasher.sha256Hex(raw));
        entity.setExpiresAt(Instant.now().plus(jwtProperties.getRefreshTtlDays(), ChronoUnit.DAYS));
        entity.setCreatedAt(Instant.now());
        refreshTokenRepository.save(entity);
        return raw;
    }
}
