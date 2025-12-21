package commerce.menus;

import commerce.Category;
import commerce.CommerceSystem;
import commerce.Customer;
import commerce.IO;
import commerce.Menu;
import java.util.ArrayList;
import java.util.List;

public class MainMenu implements Menu {
  private final Customer customer;

  public MainMenu(Customer customer) {
    this.customer = customer;
  }

  @Override
  public Menu show(CommerceSystem cs, IO io) {
    List<IO.Choice> choices = new ArrayList<>();

    int categoryStart;
    int categoryEnd;

    List<Category> categories = cs.getCategories();

    // TODO: category 가 없을 경우 처리
    int menuIndex = 1;

    for (final Category category : categories) {
      choices.add(new IO.Choice(category.getName(), menuIndex, category));
      menuIndex++;
    }

    // TODO: 어드민을 위한 액션 추가
    // TODO: 사용자를 위한 액션 추가

    // 프로그램 종료 옵션 추가
    choices.add(new IO.Choice("로그아웃", 0, null));

    IO.UserInput<IO.Choice> input = io.getChoiceFromUser(choices);
    if (input.inputEnded()) {
      return null;
    }

    if (input.value().data() == null) {
      return new LoginMenu();
    }

    // STUDY: typescript랑은 다르게 java는 이런식으로 캐스팅을 해줘야 합니다.
    if (input.value().data() instanceof Category c) {
      return new ProductPurchaseMenu(customer, c, this);
    }

    assert false; // UNREACHABLE

    return null;
  }
}
