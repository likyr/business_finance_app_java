package by.bsuir.financeapp.security;

import by.bsuir.financeapp.config.GoogleOAuthProperties;
import by.bsuir.financeapp.exception.ApiException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Service
public class GoogleIdTokenVerifierService {

    private final GoogleOAuthProperties properties;
    private volatile GoogleIdTokenVerifier verifier;

    public GoogleIdTokenVerifierService(GoogleOAuthProperties properties) {
        this.properties = properties;
    }

    public boolean isConfigured() {
        return StringUtils.hasText(properties.getClientId());
    }

    private GoogleIdTokenVerifier verifier() throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier local = verifier;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (verifier != null) {
                return verifier;
            }
            String clientId = properties.getClientId().trim();
            verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(clientId))
                    .build();
            return verifier;
        }
    }

    /**
     * Проверяет JWT id_token от Google Sign-In и возвращает подтверждённый email.
     */
    public String verifyAndGetEmail(String idToken) {
        if (!isConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Вход через Google не настроен на сервере");
        }
        if (!StringUtils.hasText(idToken)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не передан id token");
        }
        try {
            GoogleIdToken token = verifier().verify(idToken);
            if (token == null) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Недействительный токен Google");
            }
            GoogleIdToken.Payload payload = token.getPayload();
            String email = payload.getEmail();
            if (!StringUtils.hasText(email)) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "В токене Google отсутствует email");
            }
            if (Boolean.FALSE.equals(payload.getEmailVerified())) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Email в Google-аккаунте не подтверждён");
            }
            return email.trim().toLowerCase();
        } catch (GeneralSecurityException | IOException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Не удалось проверить токен Google");
        }
    }
}
