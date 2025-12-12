import java.util.List;
import java.util.ArrayList;

class Main {
    public static void main(String[] args) {
        List<Product> products = getTestProducts();

        CommerceSystem commerceSystem = new CommerceSystem(products);

        commerceSystem.start();
    }

    public static List<Product> getTestProducts() {
        List<Product> products = new ArrayList<>();

        products.add(new Product("Galaxy S25", 1200000, "최신 안드로이드 스마트폰", 100));
        products.add(new Product("iPhone 16", 1350000, "Apple의 최신 스마트폰", 200));
        products.add(new Product("MacBook Pro", 2400000, "M3 칩셋이 탑재된 노트북", 300));
        products.add(new Product("AirPods Pro", 350000, "노이즈 캔슬링 무선 이어폰", 400));

        return products;
    }
}

