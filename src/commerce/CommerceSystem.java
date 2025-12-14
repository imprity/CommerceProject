package commerce;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Optional;

import commerce.menu.Menu;
import commerce.menu.MenuChoice;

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
        String header = "[카테고리 선택]\n\n";

        List<MenuChoice.Choice> choices = new ArrayList<>();
        List<Category> categoryList = new ArrayList<>();

        // 카테고리들 추가
        int categoryIndex = 1;

        for (final Category category : categories.values()) {
            choices.add(new MenuChoice.Choice(
                category.getName(),
                categoryIndex
            ));
            categoryList.add(category);
            categoryIndex++;
        }

        // 프로그램 종료 옵션 추가
        choices.add(new MenuChoice.Choice("종료 | 프로그램 종료", 0));

        return new MenuChoice(io, header, choices) {
            @Override
            public Menu onUserChoice(Choice choice) {
                if (choice.number() >= 1) {
                    return getProductSelectionMenu(io, categoryList.get(choice.number() - 1));
                }
                return null;
            }
        };
    }

    public Menu getProductSelectionMenu(IO io, Category category) {
        String header = String.format("[%s 카테고리]\n\n", category.getName());

        List<MenuChoice.Choice> choices = new ArrayList<>();

        // 상품 목록 추가
        for (int i = 0; i < category.getProductCount(); i++) {
            choices.add(new MenuChoice.Choice(
                category.getProductAt(i).toMenuString(),
                i + 1
            ));
        }

        // 뒤로가기 추가
        choices.add(new MenuChoice.Choice("뒤로가기", 0));

        return new MenuChoice(io, header, choices) {
            @Override
            public Menu onUserChoice(Choice choice) {
                if (choice.number() >= 1) {
                    System.out.printf("선택한 상품: %s\n",
                        category.getProductAt(choice.number() - 1).toMenuString());
                    return this;
                }
                return getCategoryMenu(io);
            }
        };
    }
}
