package by.bsuir.financeapp.api;

import by.bsuir.financeapp.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.UserDtos.RoleUpdateRequest;
import static by.bsuir.financeapp.dto.UserDtos.RoleUpdateResponse;
import static by.bsuir.financeapp.dto.UserDtos.UserResponse;

@RestController
@RequestMapping("/api/users")
public class UserApi {

    private final UserService userService;

    public UserApi(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getUsers() {
        return userService.getUsers();
    }

    @PutMapping("/{userId}/role")
    public ResponseEntity<RoleUpdateResponse> updateUserRole(
            @PathVariable("userId") Integer userId,
            @RequestBody RoleUpdateRequest request
    ) {
        return userService.updateUserRole(userId, request);
    }
}
