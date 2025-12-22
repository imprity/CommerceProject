package commerce.menus;

import commerce.CommerceSystem;
import commerce.Customer;
import commerce.IO;
import commerce.Menu;
import commerce.Product;
import commerce.ShoppingCartEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShoppingCartMenu implements Menu {
  private final Customer customer;
  private final Menu prevMenu;

  public ShoppingCartMenu(Customer customer, Menu prevMenu) {
    this.customer = customer;
    this.prevMenu = prevMenu;
  }

  private static record ProductAndEntry(Product product, ShoppingCartEntry entry) {}

  private List<ProductAndEntry> cartEntries;

  @Override
  public Menu show(CommerceSystem cs, IO io) {
    if (checkIfCartIsEmpty(cs)) {
      System.out.printf("\n[ %s님의 장바구니가 비어있습니다. ]\n\n", customer.name());
      return prevMenu;
    }

    System.out.printf("\n[ %s님의 장바구니 ]\n\n", customer.name());

    // cartEntries 업데이트
    {
      // 존재하지 않는 상품을 필터
      cartEntries = new ArrayList<>();
      long missingProduct = 0;

      for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
        Optional<Product> p = cs.getProductWithUUID(entry.productUUID());

        if (p.isPresent()) {
          cartEntries.add(new ProductAndEntry(p.get(), entry));
        } else {
          missingProduct++;

          try {
            cs.deleteProductFromCart(entry.productUUID(), customer);
          } catch (CommerceSystem.ProductCustomerException e) {
            // 딱히 우리가 할수 있는게 없음으로 skip
          }
        }
      }

      // 슬프게도 이미 지워진 상품에 대한 정보를 다시 얻는 방법은 없습니다.
      // 그러므로 유저한테 그냥 몇개 상품이 존재하지 않는지 알려주기.
      if (missingProduct > 0) {
        System.out.printf("죄송합니다, 장바구니 상품 %s개가 더이상 존재하지 않습니다\n\n", missingProduct);
      }
    }

    // 장바구니 출력
    {
      long totalPrice = 0;

      for (final ProductAndEntry entry : cartEntries) {
        System.out.println(formatEntry(entry));

        totalPrice += entry.product().price() * entry.entry().orderAmount();
      }
      System.out.println();
      System.out.printf("총 가격: %s\n", totalPrice);
      System.out.println();
    }

    class DeleteShoppingCart {}
    class ChangeOrderAmount {}
    class ClearShoppingCart {}
    class OrderAll {}
    class GoBack {}

    // 유저가 고를 수 있는 초이스 만들기
    List<IO.Choice> choices = new ArrayList<>();

    choices.add(new IO.Choice("주문 수량 수정", 1, new ChangeOrderAmount()));
    choices.add(new IO.Choice("장바구니 비우기", 2, new ClearShoppingCart()));
    choices.add(new IO.Choice("품목 제거", 3, new DeleteShoppingCart()));
    choices.add(new IO.Choice("전체 구매", 4, new OrderAll()));
    choices.add(new IO.Choice("뒤로가기", 0, new GoBack()));

    IO.UserInput<IO.Choice> input = io.getChoiceFromUser(choices);
    if (input.inputEnded()) {
      return null;
    }

    // 주문수량 수정
    if (input.value().data() instanceof ChangeOrderAmount) {
      return changeOrderAmount(cs, io);
    }

    // 장바구니 비우기
    if (input.value().data() instanceof ClearShoppingCart) {
      return clearShoppingCart(cs, io);
    }

    // 주문 내역 삭제
    if (input.value().data() instanceof DeleteShoppingCart) {
      return deleteShoppingCart(cs, io);
    }

    // 전체 구매
    if (input.value().data() instanceof OrderAll) {
      return orderAll(cs, io);
    }

    if (input.value().data() instanceof GoBack) {
      return prevMenu;
    }

    assert false; // UNREACHABLE
    return prevMenu;
  }

  private Menu changeOrderAmount(CommerceSystem cs, IO io) {
    IO.UserInput<IO.Choice> input;

    System.out.println("주문수량을 수정할 주문 내역을 선택해 주세요.");
    if ((input = getCartEntryFromUser(cs, io)).inputEnded()) {
      return null;
    }
    if (input.value().data() == null) {
      return this;
    }

    if (input.value().data() instanceof Product p) {
      IO.UserInput<Long> newAmount = io.getLongFromUser("새 주문 수량을 입력해주세요> ");
      if (newAmount.inputEnded()) {
        return null;
      }

      try {
        cs.changeCartOrderAmount(p.uuid(), customer, newAmount.value());
        System.out.printf("\"%s\" 상품 주문 수량을 성공적으로 변경했습니다..\n", p.name());
        return this;
      } catch (CommerceSystem.ProductCustomerException e) {
        System.out.println(e.getMessage());
        return this;
      }
    }

    assert false; // UNREACHABLE
    return null;
  }

  private Menu clearShoppingCart(CommerceSystem cs, IO io) {
    System.out.print("장바구니를 비우시겠습니까?\n\n");

    IO.UserInput<Boolean> yesOrNo;
    if ((yesOrNo = io.getYesOrNoFromUser("네", "아니요")).inputEnded()) {
      return null;
    }

    if (yesOrNo.value()) {
      try {
        cs.clearShoppingCart(customer);
        System.out.println("장바구니가 성공적으로 비워졌습니다.");
        return prevMenu; // 장바구니가 비었음으로 전 메뉴로 이동
      } catch (CommerceSystem.ProductCustomerException e) {
        System.out.println(e.getMessage());
        return this;
      }
    } else {
      return this;
    }
  }

  private Menu deleteShoppingCart(CommerceSystem cs, IO io) {
    IO.UserInput<IO.Choice> input;

    System.out.println("삭제하실 주문 내역을 선택해 주세요.");
    if ((input = getCartEntryFromUser(cs, io)).inputEnded()) {
      return null;
    }
    if (input.value().data() == null) {
      return this;
    }

    if (input.value().data() instanceof Product p) {
      try {
        cs.deleteProductFromCart(p.uuid(), customer);
        System.out.printf("\"%s\" 상품이 성공적으로 장바구니에서 제거되었습니다.\n", p.name());
        return this;
      } catch (CommerceSystem.ProductCustomerException e) {
        System.out.println(e.getMessage());
        return this;
      }
    }

    assert false; // UNREACHABLE
    return null;
  }

  private Menu orderAll(CommerceSystem cs, IO io) {
    System.out.print("구매를 진행 하시겠습니까??\n\n");

    IO.UserInput<Boolean> yesOrNo;
    if ((yesOrNo = io.getYesOrNoFromUser("네", "아니요")).inputEnded()) {
      return null;
    }

    if (yesOrNo.value()) {
      boolean hadError = false;

      List<Product> successProducts = new ArrayList<Product>();
      List<Product> failedProducts = new ArrayList<Product>();

      for (final ProductAndEntry entry : cartEntries) {
        try {
          cs.purchaseProduct(entry.product().uuid(), customer, entry.entry().orderAmount());
          successProducts.add(entry.product());
        } catch (CommerceSystem.ProductCustomerException e) {
          System.out.printf("\"%s\" 상품 구매에 실패했습니다. %s\n", entry.product().name(), e.getMessage());
          failedProducts.add(entry.product());
          hadError = true;
        }
      }

      // 구매 실패한 상품들을 장바구니에서 삭제
      if (!failedProducts.isEmpty()) {
        System.out.println("구매 실패한 목록을 장바구니에서 삭제하시겠습니까까?\n");

        yesOrNo = io.getYesOrNoFromUser("네", "아니요");
        if (yesOrNo.inputEnded()) {
          return null;
        }

        if (yesOrNo.value()) {
          for (final Product p : failedProducts) {
            try {
              cs.deleteProductFromCart(p.uuid(), customer);
            } catch (CommerceSystem.ProductCustomerException e) {
              System.out.println(e.getMessage());
              hadError = true;
            }
          }
        }
      }

      // 구매 성공한 상품들을 장바구니에서 삭제
      for (final Product p : successProducts) {
        try {
          cs.deleteProductFromCart(p.uuid(), customer);
        } catch (CommerceSystem.ProductCustomerException e) {
          System.out.println(e.getMessage());
          hadError = true;
        }
      }

      if (!hadError) {
        System.out.println("장바구니 품목을 성공적으로 구매했습니다.");
      }

      if (checkIfCartIsEmpty(cs)) {
        return prevMenu;
      } else {
        return this;
      }
    } else {
      return this;
    }
  }

  private IO.UserInput<IO.Choice> getCartEntryFromUser(CommerceSystem cs, IO io) {
    List<IO.Choice> choices = new ArrayList<>();

    int menuIndex = 1;

    for (final ProductAndEntry entry : cartEntries) {
      choices.add(new IO.Choice(formatEntry(entry), menuIndex, entry.product()));

      menuIndex++;
    }

    choices.add(new IO.Choice("취소", 0, null));

    return io.getChoiceFromUser(choices);
  }

  private boolean checkIfCartIsEmpty(CommerceSystem cs) {
    return cs.getCustomerShoppingCart(customer).isEmpty();
  }

  private String formatEntry(ProductAndEntry entry) {
    long entryPrice = entry.product().price() * entry.entry().orderAmount();

    return entry.product().toMenuStringNoStock()
        + String.format(" | %s개 | %s원", entry.entry().orderAmount(), entryPrice);
  }
}
