package commerce;

public record ShoppingCartEntry(Customer customer, Product product, long orderAmount) {}
