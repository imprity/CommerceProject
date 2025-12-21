package commerce;

public class Customer {
  public enum CustomerTier {
    BRONZE(),
    SILVER(),
    GOLD(),
    PLATINUM()
  }

  private String id;
  private String name;
  private String email;
  private CustomerTier tier;

  public Customer(String id, String name, String email, CustomerTier tier) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.tier = tier;
  }

  public String getId() {
    return this.id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public CustomerTier getTier() {
    return tier;
  }

  public void setTier(CustomerTier tier) {
    this.tier = tier;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
