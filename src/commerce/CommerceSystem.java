package commerce;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Optional;

class CommerceSystem {
    private final LinkedHashMap<String, Category> categories = new LinkedHashMap<>();

    public CommerceSystem() {
    }

    public void addCategory(String name, List<Product> products) {
        Category category = new Category(name, products);
        categories.put(name, category);
    }

    public void addCategory(String name) {
        Category category = new Category(name);
        categories.put(name, category);
    }

    public Optional<Category> getCategoryByName(String name) {
        return Optional.ofNullable(categories.get(name));
    }

    public void start() {
        IO io = new IO();

        Menu m = getCategoryMenu(io);

        while (m != null) {
            m = m.show();
        }
    }

    public Menu getCategoryMenu(IO io) {
        List<IO.Choice> choices = new ArrayList<>();
        List<Category> categoryList = new ArrayList<>();

        // 카테고리들 추가
        int categoryIndex = 1;

        for (final Category category : categories.values()) {
            choices.add(new IO.Choice(
                category.getName(),
                categoryIndex
            ));
            categoryList.add(category);
            categoryIndex++;
        }

        // 프로그램 종료 옵션 추가
        choices.add(new IO.Choice("종료 | 프로그램 종료", 0));

        return () -> {
            System.out.print("[카테고리 선택]\n\n");

            IO.UserInput<Integer> choice = io.getChoiceFromUser(choices);
            if (choice.inputEnded()) {
                return null;
            }
            if (choice.value() >= 1) {
                return getProductSelectionMenu(io, categoryList.get(choice.value() - 1));
            }
            return null;
        };
    }

    public Menu getProductSelectionMenu(IO io, Category category) {
        List<IO.Choice> choices = new ArrayList<>();

        // 상품 목록 추가
        for (int i = 0; i < category.getProductCount(); i++) {
            choices.add(new IO.Choice(
                category.getProductAt(i).toMenuString(),
                i + 1
            ));
        }

        // 뒤로가기 추가
        choices.add(new IO.Choice("뒤로가기", 0));

        // lambda로 하면 this가 CommerceSystem이라고 컴파일러가 생각해서 그렇게는 못하네요...
        return new Menu() {
            @Override
            public Menu show() {
                System.out.printf("[%s 카테고리]\n\n", category.getName());

                IO.UserInput<Integer> choice = io.getChoiceFromUser(choices);
                if (choice.inputEnded()) {
                    return null;
                }
                if (choice.value() >= 1) {
                    System.out.printf("선택한 상품: %s\n",
                        category.getProductAt(choice.value() - 1).toMenuString());
                    return this;
                }
                return getCategoryMenu(io);
            }
        };
    }
}
