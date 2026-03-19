// Mirrors: public record ItemResponse(Long id, String name, String description, Double price, Long userId)
export interface ItemResponse {
  id: number;
  name: string;
  description: string;
  price: number;
  userId: number;
}

// Mirrors: public record ItemRequest(@NotBlank String name, String description, @NotNull @Positive Double price, @NotNull Long userId)
export interface ItemRequest {
  name: string;
  description: string;
  price: number;
  userId: number;
}
