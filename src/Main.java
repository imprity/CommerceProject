import java.util.List;
import java.util.ArrayList;

class Main {
    static final List<Product> products = new ArrayList<>();

    public static void main(String[] args) {
        addTestProducts();

        UI ui = new UI();

        List<UI.Choice> choices = new ArrayList<>();

        for (int i = 0; i < products.size(); i++) {
            choices.add(new UI.Choice(products.get(i).toMenuString(), i + 1));
        }
        choices.add(new UI.Choice("종료 | 프로그램 종료", 0));

        while (true) {
            System.out.println("[ 전자제품 카테고리 ]");
            System.out.println();
            UI.UserInput<UI.Choice> c = ui.getChoiceFromUser(choices);

            if (c.inputEnded()) {
                break;
            }

            if (c.value().number() == 0) {
                break;
            }

            System.out.println("선택학 상품: " + c.value().name());
            System.out.println();
        }
    }

    public static void addTestProducts() {
        products.add(new Product("Galaxy S25", 1200000, "최신 안드로이드 스마트폰", 100));
        products.add(new Product("iPhone 16", 1350000, "Apple의 최신 스마트폰", 200));
        products.add(new Product("MacBook Pro", 2400000, "M3 칩셋이 탑재된 노트북", 300));
        products.add(new Product("AirPods Pro", 350000, "노이즈 캔슬링 무선 이어폰", 400));
    }
}

