package commerce;

import commerce.menus.LoginMenu;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class CommerceSystem {
  private final LinkedHashMap<String, Category> categories = new LinkedHashMap<>();

  private final Map<String, Customer> customers = new HashMap<>();
  private final Map<String, Map<UUID, ShoppingCartEntry>> customerCarts = new HashMap<>();

  public CommerceSystem() {}

  // =========================
  // Category
  // =========================

  public void addCategory(String name, List<Product> products) {
    Category category = new Category(name, products, true);
    categories.put(name, category);
  }

  public void addCategory(String name) {
    Category category = new Category(name);
    categories.put(name, category);
  }

  public List<Category> getCategories() {
    List<Category> categoryList = new ArrayList<>(categories.values());

    return categoryList;
  }

  public Optional<Category> getCategoryByName(String name) {
    return Optional.ofNullable(categories.get(name));
  }

  // =========================
  // Customer
  // =========================

  public void addCustomer(Customer customer) {
    customers.put(customer.getId(), customer);
  }

  public Optional<Customer> getCustomerWithID(String id) {
    return Optional.ofNullable(this.customers.get(id));
  }

  // =========================
  // Business Logic
  // =========================

  public boolean doesProductExist(UUID uuid) {
    boolean exists = false;
    for (final Category c : categories.values()) {
      if (c.doesProductExist(uuid)) {
        exists = true;
        break;
      }
    }
    return exists;
  }

  // STUDY :
  //
  // https://inpa.tistory.com/entry/JAVA-%E2%98%95-%EC%A7%81%EB%A0%AC%ED%99%94Serializable-%EC%99%84%EB%B2%BD-%EB%A7%88%EC%8A%A4%ED%84%B0%ED%95%98%EA%B8%B0
  // https://soft.plusblog.co.kr/76
  //
  // ... 네 저는 이게 직렬화가 절대 안될거라 생각합니다.
  @SuppressWarnings("serial")
  public static class ProductCustomerException extends Exception {
    public enum Cause {
      OUT_OF_STOCK(),
      ORDER_EXCEEDS_STOCK(),
      UNKNOWN_PRODUCT()
    }

    private final Product product;
    private final Customer customer;

    private final ProductCustomerException.Cause cause;

    public ProductCustomerException(
        String msg, Product product, Customer customer, ProductCustomerException.Cause cause) {
      super(msg);

      this.product = product;
      this.customer = customer;

      this.cause = cause;
    }
  }

  public void addProductToCustomerCart(Product product, Customer customer, long orderAmount)
      throws ProductCustomerException {

    // 상품이 존재하는지 체크
    if (!this.doesProductExist(product.uuid())) {
      throw new ProductCustomerException(
          String.format("상품 \"%s\"은 존재하지 않습니다", product.name()),
          product,
          customer,
          ProductCustomerException.Cause.UNKNOWN_PRODUCT);
    }

    // 상품 재고가 다 떨어졌는지 체크
    if (product.inStock() <= 0) {
      throw new ProductCustomerException(
          String.format("\"%s\" 상품 재고가 다 떨어졌습니다.", product.name()),
          product,
          customer,
          ProductCustomerException.Cause.OUT_OF_STOCK);
    }

    // 주문 수량이 상품 재고보다 더 많은지 체크
    if (product.inStock() < orderAmount) {
      throw new ProductCustomerException(
          String.format("주문 수량이 \"%s\" 상품 재고보다 더 큽니다.", product.name()),
          product,
          customer,
          ProductCustomerException.Cause.ORDER_EXCEEDS_STOCK);
    }

    // NOTE : 상품 재고 수량은 실제 구매 때 업데이트 됩니다.
    // // 상품 재고 수량 업데이트
    // Product clone = new Product(
    //     product.uuid(),
    //     product.name(),
    //     product.price(),
    //     product.description(),
    //     product.inStock() - orderAmount
    // );
    //
    // for (final Category c : categories.values()) {
    //   c.updateProduct(product.uuid(), product);
    // }

    // 실제로 쇼핑카트에 상품을 추가
    Map<UUID, ShoppingCartEntry> cart = customerCarts.get(customer.getId());

    if (cart == null) {
      cart = new HashMap<>();
      customerCarts.put(customer.getId(), cart);
    }

    ShoppingCartEntry entry = cart.get(product.uuid());

    if (entry == null) {
      entry = new ShoppingCartEntry(customer, product, orderAmount);
    } else {
      entry = new ShoppingCartEntry(customer, product, entry.orderAmount() + orderAmount);
    }

    cart.put(product.uuid(), entry);
  }

  public void handlePurchase(Product product, Customer customer) {
    System.out.println("TODO: handle purchase");
  }

  public Collection<ShoppingCartEntry> getCustomerShoppingCart(Customer customer) {
    Map<UUID, ShoppingCartEntry> cart = customerCarts.get(customer.getId());

    if (cart == null) {
      cart = new HashMap<>();
      customerCarts.put(customer.getId(), cart);
    }

    return Collections.unmodifiableCollection(cart.values());
  }

  public void start() {
    IO io = new IO();

    Menu m = new LoginMenu();

    while (m != null) {
      m = m.show(this, io);
    }
  }
}
