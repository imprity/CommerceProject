package commerce.menus;

import commerce.Category;
import commerce.CommerceSystem;
import commerce.Customer;
import commerce.IO;
import commerce.Menu;
import commerce.Product;
import commerce.ShoppingCartEntry;
import java.util.ArrayList;
import java.util.List;

public class ProductPurchaseMenu implements Menu {
  private final Customer customer;
  private final Category category;
  private final Menu prevMenu;

  public ProductPurchaseMenu(Customer customer, Category category, Menu prevMenu) {
    this.customer = customer;
    this.category = category;
    this.prevMenu = prevMenu;
  }

  @Override
  public Menu show(CommerceSystem cs, IO io) {
    System.out.printf("\n[ %s 카테고리 ]\n\n", category.getName());

    List<IO.Choice> choices = new ArrayList<>();
    // 카테고리 상품 추가
    for (int i = 0; i < category.getProductCount(); i++) {
      Product p = category.getProductAt(i);
      // 혹시 모르니까 재고가 0인 품목은 제외하기
      // NOTE : 이게 프론트엔드 이렇게 맘대로 정하는게 맞나?
      if (p.inStock() > 0) {
        choices.add(new IO.Choice(p.toMenuString(), i + 1, p));
      }
    }

    choices.add(new IO.Choice("뒤로가기", 0, null));

    IO.UserInput<IO.Choice> input = io.getChoiceFromUser(choices);
    if (input.inputEnded()) {
      return null;
    }

    if (input.value().data() == null) {
      return prevMenu;
    }

    if (input.value().data() instanceof Product product) {
      return addProductToCustomerCart(cs, io, product);
    }

    assert false; // UNREACHABLE

    return null;
  }

  private Menu addProductToCustomerCart(CommerceSystem cs, IO io, Product product) {
    // 상품을 장바구니에 넣을건지 물어보기
    System.out.println(product.toMenuStringNoStock());
    System.out.print("위 상품을 장바구니에 추가하시겠습니까?\n\n");

    IO.UserInput<Boolean> yesOrNo = io.getYesOrNoFromUser("확인", "취소");
    if (yesOrNo.inputEnded()) {
      return null;
    }

    // 유저의 취소
    if (!yesOrNo.value()) {
      return this;
    }

    // 장바구니에 물품을 넣는게 가능은 한지 체크
    try {
      cs.canAddProductToCustomerCart(product.uuid(), customer, 1);
    } catch (CommerceSystem.ProductCustomerException e) {
      System.out.println(e.getMessage());
      return this;
    }

    IO.UserInput<Long> orderAmount = io.getLongFromUser("주문 수량을 입력해 주세요> ");
    if (orderAmount.inputEnded()) {
      return null;
    }

    // 주문 수량이 바뀔 시 또 따른 에러가 날 수 있음으로 핸들
    try {
      cs.canAddProductToCustomerCart(product.uuid(), customer, orderAmount.value());
    } catch (CommerceSystem.ProductCustomerException e) {
      System.out.println(e.getMessage());
      return this;
    }

    // 실제로 장바구니에 추가
    try {
      cs.addProductToCustomerCart(product.uuid(), customer, orderAmount.value());
    } catch (CommerceSystem.ProductCustomerException e) {
      // ...저 위 뻘짓을 했는데도 에러가 났을경우 처리
      System.out.println(e.getMessage());
      return this;
    }

    // TESTTESTTESTTESTTESTTESTTESTTEST
    System.out.println();
    for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
      System.out.println(
          cs.getProductWithUUID(entry.productUUID()).orElse(Product.NONE).toMenuString()
              + " "
              + entry.orderAmount()
              + "개");
    }
    System.out.println();
    // TESTTESTTESTTESTTESTTESTTESTTEST

    return this;
  }
}
