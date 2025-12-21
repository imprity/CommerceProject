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
    List<IO.Choice> choices = new ArrayList<>();

    for (int i = 0; i < category.getProductCount(); i++) {
      Product p = category.getProductAt(i);
      choices.add(new IO.Choice(p.toMenuString(), i + 1, p));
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
      System.out.println(product.toMenuStringNoStock());
      System.out.print("위 상품을 장바구니에 추가하시겠습니까?\n\n");

      IO.UserInput<Boolean> yesOrNo = io.getYesOrNoFromUser("확인", "취소");
      if (yesOrNo.inputEnded()) {
        return null;
      }

      // TODO : 장바구니 추가 전 추가 가능한지 체크하기

      if (yesOrNo.value()) {
        try {
          // TODO : 주문 수량 입력 지원
          cs.addProductToCustomerCart(product, customer, 1);
        } catch (Exception e) {
          // TODO : 예외처리
          e.printStackTrace();
        }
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

    assert false; // UNREACHABLE

    return null;
  }
}
