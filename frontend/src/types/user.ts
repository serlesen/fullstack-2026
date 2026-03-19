// Mirrors: public record UserResponse(Long id, String name, String email, LocalDateTime joinedAt)
export interface UserResponse {
  id: number;
  name: string;
  email: string;
  joinedAt: string;
}

// Mirrors: public record UserRequest(@NotBlank String name, @NotBlank @Email String email)
export interface UserRequest {
  name: string;
  email: string;
}
