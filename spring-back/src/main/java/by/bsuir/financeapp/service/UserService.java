package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

import static by.bsuir.financeapp.dto.UserDtos.RoleUpdateRequest;
import static by.bsuir.financeapp.dto.UserDtos.RoleUpdateResponse;
import static by.bsuir.financeapp.dto.UserDtos.UserResponse;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getEmail(), user.getRole()))
                .toList();
    }

    public ResponseEntity<RoleUpdateResponse> updateUserRole(Integer userId, RoleUpdateRequest request) {
        String role = request.role();
        if (!"User".equals(role) && !"Admin".equals(role)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Недопустимая роль. Используйте 'User' или 'Admin'");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь с ID " + userId + " не найден"));

        user.setRole(role);
        userRepository.save(user);

        RoleUpdateResponse response = new RoleUpdateResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                "Роль пользователя успешно обновлена"
        );
        return ResponseEntity.ok(response);
    }
}
