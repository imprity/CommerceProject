package commerce;

import java.util.Arrays;

class Main {
    public static void main(String[] args) {
        CommerceSystem commerceSystem = new CommerceSystem();

        addTestProducts(commerceSystem);

        commerceSystem.start();
    }

    public static void addTestProducts(CommerceSystem cs) {
        // 전자제품
        cs.addCategory(
            "전자제품",
            Arrays.asList(
                new Product("Galaxy S25", 1200000, "최신 안드로이드 스마트폰", 100),
                new Product("iPhone 16", 1350000, "Apple의 최신 스마트폰", 200),
                new Product("MacBook Pro", 2400000, "M3 칩셋이 탑재된 노트북", 300),
                new Product("AirPods Pro", 350000, "노이즈 캔슬링 무선 이어폰", 400)
            )
        );

        // 의류
        cs.addCategory(
            "의류",
            Arrays.asList(
                new Product("포근한 잠옷", 300000, "입으면 잠이 솔솔 오는 잠옷", 100),
                new Product("청바지", 110000, "아니, 바지가 이리 파랄 수가!!", 200),
                new Product("티셔츠", 25000, "매우 편한 티셔츠", 300),
                new Product("회색 양말", 5000, "칙칙한 양말 D:", 400)
            )
        );

        // 의류
        cs.addCategory(
            "식품",
            Arrays.asList(
                new Product("포카칩", 1500, "손이가요, 손이가, 포카칩에 손이가요", 100),
                new Product("에너지 드링크", 1500, "하루에 한잔마 마셔야 하는 음료", 200),
                new Product("고급진 커피", 10000, "비싼 맛에 먹는 커피", 300),
                new Product("싼 커피", 1000, "싼 맛에 먹는 커피", 400)
            )
        );
    }
}

