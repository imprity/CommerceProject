package commerce;

import java.util.UUID;

// TODO: inStock (주문 수량)을 Product에서 분리

public record Product(UUID uuid, String name, long price, String description, long inStock) {
  public static final Product NONE =
      new Product(UUID.fromString("00000000-0000-0000-0000-000000000000"), "", 0, "", 0);

  public String toMenuString() {
    // TODO: 원표시에 쉼표 넣기
    return String.format("%s | %s원 | %s | 재고: %s개", name, price, description, inStock);
  }

  public String toMenuStringNoStock() {
    // TODO: 원표시에 쉼표 넣기
    return String.format("%s | %s원 | %s", name, price, description);
  }
}
