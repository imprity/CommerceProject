package commerce;

public record Customer(String id, String name, String email, CustomerTier tier) {
  public enum CustomerTier {
    BRONZE(),
    SILVER(),
    GOLD(),
    PLATINUM()
  }
}
