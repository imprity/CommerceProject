package commerce;

import commerce.menus.LoginMenu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class CommerceSystem {
  private final LinkedHashMap<String, Category> categories = new LinkedHashMap<>();

  private final Map<String, Customer> customers = new HashMap<>();
  private final Map<String, ShoppingCart> customerCarts = new HashMap<>();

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
    return new ArrayList<>(categories.values());
  }

  public Optional<Category> getCategoryByName(String name) {
    return Optional.ofNullable(categories.get(name));
  }

  // =========================
  // Product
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

  public Optional<Product> getProductWithUUID(UUID productUUID) {
    for (Category c : categories.values()) {
      Optional<Product> p = c.getProductWithUUID(productUUID);
      if (p.isPresent()) {
        return p;
      }
    }

    return Optional.empty();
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
    ShoppingCart cart = customerCarts.get(customer.getId());

    if (cart == null) {
      cart = new ShoppingCart();
      customerCarts.put(customer.getId(), cart);
    }

    cart.putProduct(product, orderAmount);
  }

  public void handlePurchase(Product product, Customer customer) {
    System.out.println("TODO: handle purchase");
  }

  /**
   * 고객의 장바구니 목록을 반환합니다.
   *
   * <p>반환된 리스트엔 지금은 존재하지 않는 상품도 포함 되 있을 수 있습니다.
   *
   * <p>이는 프론트엔드 쪽이 존재하지 않는 상품이 있을경우 어떻게 처리할지 더 잘 알거라 생각하기 때문입니다.
   *
   * @param customer 고객
   * @return 상품 목록
   */
  public List<ShoppingCartEntry> getCustomerShoppingCart(Customer customer) {
    ShoppingCart cart = customerCarts.get(customer.getId());

    if (cart == null) {
      cart = new ShoppingCart();
      customerCarts.put(customer.getId(), cart);
    }

    return cart.getEntries().stream()
        .sorted(
            (a, b) -> {
              Optional<Product> ap = getProductWithUUID(a.productUUID());
              Optional<Product> bp = getProductWithUUID(b.productUUID());
              if (ap.isEmpty() && bp.isEmpty()) {
                return 0;
              }

              if (ap.isEmpty()) {
                return 1; // b 가 먼저
              }

              if (bp.isEmpty()) {
                return -1; // a 가 먼저
              }

              return ap.get().name().compareTo(bp.get().name());
            })
        .collect(Collectors.toList());
  }

  public void start() {
    IO io = new IO();

    Menu m = new LoginMenu();

    while (m != null) {
      m = m.show(this, io);
    }
  }
}
