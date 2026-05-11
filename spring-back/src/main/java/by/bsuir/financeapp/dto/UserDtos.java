package by.bsuir.financeapp.dto;

import jakarta.validation.constraints.NotBlank;

public class UserDtos {

    public record AuthRequest(
            String email,
            String password
    ) {
    }

    public record GoogleAuthRequest(
            @NotBlank(message = "Не передан id token")
            String idToken
    ) {
    }

    public record UserResponse(
            Integer id,
            String email,
            String role
    ) {
    }

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            UserResponse user
    ) {
    }

    public record RefreshRequest(
            String refreshToken
    ) {
    }

    public record RoleUpdateRequest(
            String role
    ) {
    }

    public record RoleUpdateResponse(
            Integer id,
            String email,
            String role,
            String message
    ) {
    }
}

