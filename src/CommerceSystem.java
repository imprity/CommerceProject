import java.util.List;
import java.util.ArrayList;

class CommerceSystem {
    private final List<Product> products;

    public CommerceSystem(List<Product> products) {
        this.products = products;
    }

    public void start() {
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
}
