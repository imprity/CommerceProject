package commerce;

import java.util.List;
import java.util.ArrayList;

class Category {
    private final List<Product> products;

    private final String name;

    public Category(String name) {
        this.name = name;
        this.products = new ArrayList<>();
    }

    public Category(String name, List<Product> products) {
        this.name = name;
        this.products = products;
    }

    public String getName() {
        return this.name;
    }

    public void addProduct(Product product) {
        this.products.add(product);
    }

    public void addAllProducts(List<Product> products) {
        this.products.addAll(products);
    }

    public int getProductCount() {
        return this.products.size();
    }

    public Product getProductAt(int at) {
        return this.products.get(at);
    }
}
