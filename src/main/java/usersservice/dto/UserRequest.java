package usersservice.dto;

public record UserRequest(String username, String password, String email, String role) {
}
