package commerce;

record Product(
    String name,
    long price,
    String description,
    long inStock
) {
    String toMenuString() {
        // TODO: 원표시에 쉼표 넣기
        return String.format(
            "%s | %s원 | %s | 재고: %s개",
            name, price, description, inStock
        );
    }
}
