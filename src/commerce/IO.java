package commerce;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class IO {
  // \n\r\u2028\u2029\u0085            - 줄바꿈 문자들 (java.util.Scanner LINE_SEPARATOR_PATTERN 에서 복붙)
  // [^\n\r\u2028\u2029\u0085]*        - 줄바꿈 문자가 아닌 것의 연속
  // (?:\r\n|[\n\r\u2028\u2029\u0085]) - \r\n 이나 혹은 하나의 줄바꿈 문자
  //
  // 마지막이 [\n\r\u2028\u2029\u0085]+ 가 아닌 (?:\r\n|[\n\r\u2028\u2029\u0085])인 이유는
  //
  // 예를 들어 scanner의 버퍼에 '안녕\r'이 들어있을경우 전자의 경우, scanner가 '이정도면 됬지뭐' 하고 일찍 matching을 해버립니다.
  // 하지만 후자의 경우 scanner의 버퍼에 '안녕\r'이 들어있을경우, '잠깐! \n이 추가 되면 matching이 달라질 수도 있어! 입력 더줘!'
  // 하고 잘 기다려 줍니다.
  private static final String SCANNER_PATTERN =
      "[^\n\r\u2028\u2029\u0085]*(?:\r\n|[\n\r\u2028\u2029\u0085])";

  private final Scanner scanner = new Scanner(System.in);

  public record UserInput<T>(T value, boolean inputEnded) {}

  public UserInput<String> getLineFromUser(String question) {
    System.out.print(question);

    String line;

    line = scanner.findWithinHorizon(SCANNER_PATTERN, 0);

    boolean inputEnded = false;

    if (line == null) {
      scanner.close();
      inputEnded = true;
      line = "";
    }

    line = line.trim();

    return new UserInput<>(line, inputEnded);
  }

  private UserInput<Long> getLongOrIntFromUser(String question, boolean getInt) {
    UserInput<String> input = getLineFromUser(question);

    while (true) {
      // Input이 끝났음
      if (input.inputEnded()) {
        return new UserInput<>(0L, true);
      }

      // 빈 입력, 다시질문
      if (input.value().isEmpty()) {
        input = getLineFromUser("입력이 없습니다. 다시 입력해주세요: ");
        continue;
      }

      // 정수를 입력했는지 확인
      if (!Util.isStringInteger(input.value())) {
        input = getLineFromUser(String.format("%s는 숫자가 아닙니다. 다시 입력해주세요: ", input.value()));
        continue;
      }

      long longNumber = 0;
      int intNumber = 0;

      if (getInt) {
        // int는 -2^31 부터 2^31 - 1 까지 밖에 저장을 못함으로 체크
        try {
          intNumber = Integer.parseInt(input.value());
        } catch (NumberFormatException e) {
          input = getLineFromUser(String.format("%s는 너무 큰 숫자 입니다. 다시 입력해주세요: ", input.value()));
          continue;
        }
      } else {
        // long은 -2^63 부터 2^63 - 1 까지 밖에 저장을 못함으로 체크
        try {
          longNumber = Long.parseLong(input.value());
        } catch (NumberFormatException e) {
          input = getLineFromUser(String.format("%s는 너무 큰 숫자 입니다. 다시 입력해주세요: ", input.value()));
          continue;
        }
      }

      if (getInt) {
        return new UserInput<>((long) intNumber, false);
      } else {
        return new UserInput<>(longNumber, false);
      }
    }
  }

  public UserInput<Integer> getIntFromUser(String question) {
    UserInput<Long> input = getLongOrIntFromUser(question, true);
    if (input.inputEnded()) {
      return new UserInput<>(0, true);
    }
    return new UserInput<>(input.value().intValue(), false);
  }

  public UserInput<Long> getLongFromUser(String question) {
    return getLongOrIntFromUser(question, false);
  }

  public record Choice(String name, int number, Object data) {}

  // TODO : 선택지 가 없을 경우 처리
  // TODO : 선택지 위에 헤더 추가 기능 구현

  public UserInput<Choice> getChoiceFromUser(List<Choice> choices) {
    // 선택지 출력
    for (Choice choice : choices) {
      System.out.printf("%s. %s\n", choice.number(), choice.name());
    }
    System.out.println();
    UserInput<Long> input = getLongFromUser("> ");

    // 유저한테 숫자 입력을 받을려고 시도하기
    while (true) {
      if (input.inputEnded()) {
        return new UserInput<>(null, true);
      }

      for (final Choice choice : choices) {
        if (choice.number() == input.value()) {
          return new UserInput<>(choice, false);
        }
      }

      // 선택지에서 고른게 없으므로 다시 질문
      input = getLongFromUser(String.format("%s는 선택지에 없습니다. 다시 입력해주세요: ", input.value()));
    }
  }

  public UserInput<Boolean> getYesOrNoFromUser(String yes, String no) {
    UserInput<Choice> input =
        getChoiceFromUser(Arrays.asList(new Choice(yes, 1, null), new Choice(no, 2, null)));
    if (input.inputEnded()) {
      return new UserInput<>(false, true);
    }

    if (input.value().number() == 1) {
      return new UserInput<>(true, false);
    }

    return new UserInput<>(false, false);
  }
}
