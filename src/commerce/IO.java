package commerce;

import java.util.Scanner;

public class IO {
    // \n\r\u2028\u2029\u0085            - 줄바꿈 문자들 (java.util.Scanner LINE_SEPARATOR_PATTERN 에서 복붙)
    // [^\n\r\u2028\u2029\u0085]*        - 줄바꿈 문자가 아닌 것의 연속
    // (?:\r\n|[\n\r\u2028\u2029\u0085]) - \r\n 이나 혹은 하나의 줄바꿈 문자
    //
    // 마지막이 [\n\r\u2028\u2029\u0085]+ 가 아닌 (?:\r\n|[\n\r\u2028\u2029\u0085])인 이유는
    //
    // 예를 들어 scanner의 버퍼에 '안녕\r'이 들어있을경우 전자의 경우, scanner가 '이정도면 됬지뭐' 하고 일찍 matching을 해버립니다.
    // 하지만 후자의 경우 scanner의 버퍼에 '안녕\r'이 들어있을경우, '잠깐! \n이 추가 되면 matching이 달라질 수도 있어! 입력 더줘!' 하고 잘 기다려 줍니다.
    private static final String SCANNER_PATTERN = "[^\n\r\u2028\u2029\u0085]*(?:\r\n|[\n\r\u2028\u2029\u0085])";

    private final Scanner scanner = new Scanner(System.in);

    public record UserInput<T>(
        T value,
        boolean inputEnded
    ) {
    }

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
}

