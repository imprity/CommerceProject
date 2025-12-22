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

  @Override
  public Menu show(CommerceSystem cs, IO io) {
    if (checkIfCartIsEmpty(cs)) {
      System.out.printf("\n[ %s님의 장바구니가 비어있습니다. ]\n\n", customer.name());
      return prevMenu;
    }

    System.out.printf("\n[ %s님의 장바구니 ]\n\n", customer.name());

    for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
      Optional<Product> p = cs.getProductWithUUID(entry.productUUID());

      // 혹시 모르니까 존재하지 않는 상품과 재고가 0인 품목 제외
      // NOTE : 이게 프론트엔드 이렇게 맘대로 정하는게 맞나?
      if (p.isPresent() && p.get().inStock() > 0) {
        System.out.printf(p.get().toMenuStringNoStock() + " | %s개\n", entry.orderAmount());
      }
    }
    System.out.println();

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

      // 실제 구매 진행
      for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
        Optional<Product> p = cs.getProductWithUUID(entry.productUUID());

        // 혹시 모르니까 존재하지 않는 상품과 재고가 0인 품목 제외
        // NOTE : 이게 프론트엔드 이렇게 맘대로 정하는게 맞나?
        if (p.isPresent() && p.get().inStock() > 0) {
          try {
            cs.purchaseProduct(p.get().uuid(), customer, entry.orderAmount());
          } catch (CommerceSystem.ProductCustomerException e) {
            System.out.printf("\"%s\" 상품 구매에 실패했습니다. %s\n", p.get().name(), e.getMessage());
            hadError = true;
          }
        }
      }

      // 쇼핑카트 비우기
      try {
        cs.clearShoppingCart(customer);
      } catch (CommerceSystem.ProductCustomerException e) {
        System.out.printf("장바구니를 비우는데 실패했습니다. %s\n", e.getMessage());
        hadError = true;
      }

      if (!hadError) {
        System.out.println("장바구니 품목을 성공적으로 구매했습니다.");
      }

      return prevMenu;
    } else {
      return this;
    }
  }

  private IO.UserInput<IO.Choice> getCartEntryFromUser(CommerceSystem cs, IO io) {
    List<IO.Choice> choices = new ArrayList<>();

    int menuIndex = 1;

    for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
      Optional<Product> p = cs.getProductWithUUID(entry.productUUID());

      // 혹시 모르니까 존재하지 않는 상품과 재고가 0인 품목 제외
      // NOTE : 이게 프론트엔드 이렇게 맘대로 정하는게 맞나?
      if (p.isPresent() && p.get().inStock() > 0) {
        choices.add(
            new IO.Choice(
                String.format(p.get().toMenuStringNoStock() + " | %s개", entry.orderAmount()),
                menuIndex,
                p.get()));

        menuIndex++;
      }
    }

    choices.add(new IO.Choice("취소", 0, null));

    return io.getChoiceFromUser(choices);
  }

  private boolean checkIfCartIsEmpty(CommerceSystem cs) {
    for (final ShoppingCartEntry entry : cs.getCustomerShoppingCart(customer)) {
      Optional<Product> p = cs.getProductWithUUID(entry.productUUID());

      // 혹시 모르니까 존재하지 않는 상품과 재고가 0인 품목 제외
      // NOTE : 이게 프론트엔드 이렇게 맘대로 정하는게 맞나?
      if (p.isPresent() && p.get().inStock() > 0) {
        return false;
      }
    }

    return true;
  }
}
