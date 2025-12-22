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
    customers.put(customer.id(), customer);
  }

  public Optional<Customer> getCustomerWithID(String id) {
    return Optional.ofNullable(this.customers.get(id));
  }

  public boolean doesCustomerExit(Customer customer) {
    return customers.containsKey(customer.id());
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

  // TODO : 현제 대부분의 에러는 유저와 상품 정보가 둘다 필요합니다.
  // 하지만 꼭 그렇지 않은 경우도 있습니다.
  // 예를 들어 상품이 존재하지 않다거나,
  // 아니면 고객이 존재하않다거나.
  //
  // 이런 경우를 위한 에러를 따로 만들어야 하는데.... 나중에 (규모가 이거보다 5배 늘어나면)
  @SuppressWarnings("serial")
  public static class ProductCustomerException extends Exception {
    public enum Reason {
      OUT_OF_STOCK(),
      ORDER_EXCEEDS_STOCK(),
      INVALID_ORDER_AMOUNT(),
      NO_PRODUCT_IN_CART(),
      UNKNOWN_PRODUCT(),
      UNKNOWN_CUSTOMER()
    }

    private final Product product;
    private final Customer customer;

    private final ProductCustomerException.Reason reason;

    public ProductCustomerException(
        String msg, Product product, Customer customer, ProductCustomerException.Reason reason) {
      super(msg);

      this.product = product;
      this.customer = customer;

      this.reason = reason;
    }

    public Product getProduct() {
      return this.product;
    }

    public Customer getCustomer() {
      return this.customer;
    }

    public ProductCustomerException.Reason getReason() {
      return this.reason;
    }
  }

  // TODO: 이 체크문에서 에러를 던지기 보다는 에러를 돌려주는게 맞는다 생각했는데,
  // 다시 생각해 보니 throw하는게 맞습니다... throw 하는 것으로 변경

  private ProductCustomerException checkProductExist(Product product, Customer customer) {
    if (!this.doesProductExist(product.uuid())) {
      return new ProductCustomerException(
          String.format("상품 \"%s\"은 존재하지 않습니다.", product.name()),
          product,
          customer,
          ProductCustomerException.Reason.UNKNOWN_PRODUCT);
    }
    return null;
  }

  private ProductCustomerException checkCustomerExist(Product product, Customer customer) {
    if (!this.doesCustomerExit(customer)) {
      return new ProductCustomerException(
          String.format("ID \"%s\"의 고객님은 존재하지 않습니다.", customer.id()),
          product,
          customer,
          ProductCustomerException.Reason.UNKNOWN_CUSTOMER);
    }
    return null;
  }

  private ProductCustomerException checkProductOutOfStock(Product product, Customer customer) {
    if (product.inStock() <= 0) {
      return new ProductCustomerException(
          String.format("\"%s\" 상품 재고가 다 떨어졌습니다.", product.name()),
          product,
          customer,
          ProductCustomerException.Reason.OUT_OF_STOCK);
    }
    return null;
  }

  private ProductCustomerException checkOrderExceedsStock(
      Product product, Customer customer, long orderAmount, boolean addShoppingCartAmount) {

    if (addShoppingCartAmount) {
      // 주문 수량에 쇼핑카트에 이미 담긴 수량이 있으면 더하기
      ShoppingCart cart = customerCarts.get(customer.id());
      if (cart != null) {
        Optional<ShoppingCartEntry> entry = cart.getEntryForProduct(product);
        if (entry.isPresent()) {
          orderAmount += entry.get().orderAmount();
        }
      }
    }

    if (product.inStock() < orderAmount) {
      return new ProductCustomerException(
          String.format("주문 수량이 \"%s\" 상품 재고보다 더 큽니다.", product.name()),
          product,
          customer,
          ProductCustomerException.Reason.ORDER_EXCEEDS_STOCK);
    }
    return null;
  }

  private ProductCustomerException checkProductInCart(Product product, Customer customer) {
    final ProductCustomerException toReturn =
        new ProductCustomerException(
            String.format("\"%s\" 상품이 %s님 쇼핑카트에 없습니다.", product.name(), customer.name()),
            product,
            customer,
            ProductCustomerException.Reason.NO_PRODUCT_IN_CART);

    ShoppingCart cart = customerCarts.get(customer.id());
    if (cart == null) {
      return toReturn;
    }

    if (!cart.doesProductExist(product)) {
      return toReturn;
    }

    return null;
  }

  /**
   * 고객 장바구니에 상품을 추가 할 수 있는지 체크합니다. 문제 없으면 null을, 문제가 있다면 그에 관한 에러를 반환합니다.
   *
   * @param product 상품
   * @param customer 장바구니의 주인 고객
   * @param orderAmount 장바구니에 담을 수량
   * @return 문제가 없을 경우 null, 있을 경우 그에 관한 에러
   */
  public ProductCustomerException canAddProductToCustomerCart(
      Product product, Customer customer, long orderAmount) {

    // 주문 수량이 0이하일 경우 에러를 돌려주기
    if (orderAmount <= 0) {
      return new ProductCustomerException(
          "주문 수량은 0보다 커야 합니다.",
          product,
          customer,
          ProductCustomerException.Reason.INVALID_ORDER_AMOUNT);
    }

    ProductCustomerException e;

    if ((e = checkProductExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkCustomerExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkProductOutOfStock(product, customer)) != null) {
      return e;
    }
    if ((e = checkOrderExceedsStock(product, customer, orderAmount, true)) != null) {
      return e;
    }

    return null;
  }

  public void addProductToCustomerCart(Product product, Customer customer, long orderAmount)
      throws ProductCustomerException {

    // 체크
    ProductCustomerException e = canAddProductToCustomerCart(product, customer, orderAmount);
    if (e != null) {
      throw e;
    }

    // 실제로 쇼핑카트에 상품을 추가
    ShoppingCart cart = ensureCustomerCart(customer);

    cart.putProduct(product, orderAmount, true);
  }

  public ProductCustomerException canChangeCartOrderAmount(
      Product product, Customer customer, long orderAmount) {

    // 새 주문 수량이 0 미만일 경우 에러를 돌려주기
    if (orderAmount < 0) {
      return new ProductCustomerException(
          "주문 수량은 음수일 수 없습니다",
          product,
          customer,
          ProductCustomerException.Reason.INVALID_ORDER_AMOUNT);
    }

    // 만약 카트에 담김 상품 량을 0으로 바꿀려고 할 경우 삭제 시도하기.
    if (orderAmount == 0) {
      return canDeleteProductFromCart(product, customer);
    }

    ProductCustomerException e;

    if ((e = checkProductExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkCustomerExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkProductOutOfStock(product, customer)) != null) {
      return e;
    }
    if ((e = checkProductInCart(product, customer)) != null) {
      return e;
    }
    if ((e = checkOrderExceedsStock(product, customer, orderAmount, false)) != null) {
      return e;
    }

    return null;
  }

  public void changeCartOrderAmount(Product product, Customer customer, long orderAmount)
      throws ProductCustomerException {

    // 만약 카트에 담김 상품 량을 0으로 바꿀려고 할 경우 삭제 시도하기.
    if (orderAmount == 0) {
      deleteProductFromCart(product, customer);
      return;
    }

    // 체크
    ProductCustomerException e = canChangeCartOrderAmount(product, customer, orderAmount);
    if (e != null) {
      throw e;
    }

    // 실제로 쇼핑카트 주문 수량 변경
    ShoppingCart cart = ensureCustomerCart(customer);

    cart.putProduct(product, orderAmount, false);
  }

  public ProductCustomerException canDeleteProductFromCart(Product product, Customer customer) {
    ProductCustomerException e;

    if ((e = checkProductExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkCustomerExist(product, customer)) != null) {
      return e;
    }
    if ((e = checkProductInCart(product, customer)) != null) {
      return e;
    }

    return null;
  }

  public void deleteProductFromCart(Product product, Customer customer)
      throws ProductCustomerException {
    // 체크
    ProductCustomerException e = canDeleteProductFromCart(product, customer);
    if (e != null) {
      throw e;
    }

    ShoppingCart cart = ensureCustomerCart(customer);

    cart.deleteEntry(product);
  }

  public ProductCustomerException canClearShoppingCart(Customer customer) {
    ProductCustomerException e;

    if ((e = checkCustomerExist(Product.NONE, customer)) != null) {
      return e;
    }

    return null;
  }

  public void clearShoppingCart(Customer customer) throws ProductCustomerException {
    // 체크
    ProductCustomerException e = canClearShoppingCart(customer);
    if (e != null) {
      throw e;
    }

    ShoppingCart cart = ensureCustomerCart(customer);

    cart.clear();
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
    ShoppingCart cart = customerCarts.get(customer.id());

    if (cart == null) {
      cart = new ShoppingCart();
      customerCarts.put(customer.id(), cart);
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

  private ShoppingCart ensureCustomerCart(Customer customer) {
    ShoppingCart cart = customerCarts.get(customer.id());
    if (cart == null) {
      cart = new ShoppingCart();
      customerCarts.put(customer.id(), cart);
    }
    return cart;
  }

  public void start() {
    IO io = new IO();

    Menu m = new LoginMenu();

    while (m != null) {
      m = m.show(this, io);
    }
  }
}
