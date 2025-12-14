package commerce.menu;

import java.util.List;

import commerce.IO;
import commerce.Util;

// TODO : 선택지 가 없을 경우 처리

public abstract class MenuChoice extends Menu {
    public record Choice(
        String name,
        int number
    ) {
    }

    private final List<Choice> choices;
    private final String header;

    public MenuChoice(IO io, String header, List<Choice> choices) {
        super(io);
        this.header = header;
        this.choices = choices;
    }

    @Override
    public Menu show() {
        // header 출력
        System.out.print(header);

        // 선택지 출력
        for (Choice choice : choices) {
            System.out.printf("%s. %s\n", choice.number(), choice.name());
        }
        System.out.println();
        IO.UserInput<String> input = io.getLineFromUser("> ");

        // 유저한테 숫자 입력을 받을려고 시도하기
        while (true) {
            // Input이 끝났음
            if (input.inputEnded()) {
                return null;
            }

            // 빈 입력, 다시질문
            if (input.value().isEmpty()) {
                input = io.getLineFromUser("입력이 없습니다. 다시 입력해주세요: ");
                continue;
            }

            // 정수를 입력했는지 확인
            if (!Util.isStringInteger(input.value())) {
                input = io.getLineFromUser(String.format("%s는 숫자가 아닙니다. 다시 입력해주세요: ", input.value()));
                continue;
            }

            int inputNumber;

            // int는 -2^31 부터 2^31 + 1 까지 밖에 저장을 못함으로 체크
            try {
                inputNumber = Integer.parseInt(input.value());
            } catch (NumberFormatException e) {
                input = io.getLineFromUser(String.format("%s는 너무 큰 숫자 입니다. 다시 입력해주세요: ", input.value()));
                continue;
            }

            for (final Choice choice : choices) {
                if (choice.number() == inputNumber) {
                    return onUserChoice(choice);
                }
            }

            // 선택지에서 고른게 없으므로 다시 질문
            input = io.getLineFromUser(String.format("%s는 선택지에 없습니다. 다시 입력해주세요: ", input.value()));
        }
    }

    abstract protected Menu onUserChoice(Choice choice);
}
