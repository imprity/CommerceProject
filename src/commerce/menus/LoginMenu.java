package commerce.menus;

import commerce.CommerceSystem;
import commerce.Customer;
import commerce.IO;
import commerce.Menu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoginMenu implements Menu {
  @Override
  public Menu show(CommerceSystem cs, IO io) {
    // 배너 출력
    System.out.print("\n[ 장터에 온것을 환영합니다!! ]\n\n");

    // 유저가 고를 수 있는 초이스 만들기
    List<IO.Choice> choices = new ArrayList<>();

    choices.add(new IO.Choice("Login 하기", 1, null));
    choices.add(new IO.Choice("종료", 0, null));

    while (true) {
      // choice 입력 받기
      IO.UserInput<IO.Choice> input = io.getChoiceFromUser(choices);
      if (input.inputEnded()) {
        return null;
      }

      IO.Choice choice = input.value();

      if (choice.number() == 0) {
        return null;
      }

      // 유저의 로그인 시도
      IO.UserInput<String> inputID = io.getLineFromUser("\nID를 입력해 주세요: ");
      if (inputID.inputEnded()) {
        return null;
      }

      String idString = inputID.value();
      idString = idString.trim();

      // TODO : id가 valid한지 확인
      // TODO : 비밀번호 시스템 추가
      Optional<Customer> customer = cs.getCustomerWithID(idString);

      if (customer.isPresent()) {
        // 유저가 로그인 성공 했을 경우 메인 메뉴로 넘어감
        System.out.printf("\n[ 환영합니다 %s님! ]\n\n", customer.get().getName());
        return new MainMenu(customer.get());
      } else {
        // 실패시 다시 첨부터
        System.out.printf("\n[ %s는 등록되지 않은 유저 입니다. ]\n\n", inputID.value());
      }
    }
  }
}
