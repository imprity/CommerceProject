package commerce;

import java.util.Arrays;

class Main {
  public static void main(String[] args) {
    CommerceSystem commerceSystem = new CommerceSystem();

    addTestProducts(commerceSystem);
    addTestCustomers(commerceSystem);

    commerceSystem.start();
  }

  public static void addTestProducts(CommerceSystem cs) {
    // 전자제품
    cs.addCategory(
        "전자제품",
        Arrays.asList(
            new Product(null, "Galaxy S25", 1200000, "최신 안드로이드 스마트폰", 100),
            new Product(null, "iPhone 16", 1350000, "Apple의 최신 스마트폰", 200),
            new Product(null, "MacBook Pro", 2400000, "M3 칩셋이 탑재된 노트북", 300),
            new Product(null, "AirPods Pro", 350000, "노이즈 캔슬링 무선 이어폰", 400)));

    // 의류
    cs.addCategory(
        "의류",
        Arrays.asList(
            new Product(null, "포근한 잠옷", 300000, "입으면 잠이 솔솔 오는 잠옷", 100),
            new Product(null, "청바지", 110000, "아니, 바지가 이리 파랄 수가!!", 200),
            new Product(null, "티셔츠", 25000, "매우 편한 티셔츠", 300),
            new Product(null, "회색 양말", 5000, "칙칙한 양말 D:", 400)));

    // 의류
    cs.addCategory(
        "식품",
        Arrays.asList(
            new Product(null, "포카칩", 1500, "손이가요, 손이가, 포카칩에 손이가요", 100),
            new Product(null, "에너지 드링크", 1500, "하루에 한잔마 마셔야 하는 음료", 200),
            new Product(null, "고급진 커피", 10000, "비싼 맛에 먹는 커피", 300),
            new Product(null, "싼 커피", 1000, "싼 맛에 먹는 커피", 400)));
  }

  public static void addTestCustomers(CommerceSystem cs) {
    cs.addCustomer(new Customer("id_1", "철수", "id_1@google.com", Customer.CustomerTier.BRONZE));

    cs.addCustomer(new Customer("id_2", "영희", "id_2@daum.com", Customer.CustomerTier.SILVER));

    cs.addCustomer(new Customer("id_3", "가영", "id_3@naver.com", Customer.CustomerTier.GOLD));

    cs.addCustomer(new Customer("id_4", "다희", "id_4@yahoo.com", Customer.CustomerTier.PLATINUM));
  }
}
