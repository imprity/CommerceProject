package commerce;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

// TODO : Category class를 private으로 변경
public class Category {
  private final Map<UUID, Product> productMap;

  private boolean isProductListValid = false;
  private List<Product> productList;

  private final String name;

  public Category(String name) {
    this.name = name;
    this.productMap = new HashMap<>();
  }

  public Category(String name, List<Product> products, boolean ignoreProductUUID) {
    this.name = name;

    this.productMap = new HashMap<>();

    this.addAllProducts(products, ignoreProductUUID);
  }

  public String getName() {
    return this.name;
  }

  public boolean doesProductExist(UUID uuid) {
    return productMap.containsKey(uuid);
  }

  public boolean doesProductExist(Product product) {
    return productMap.containsKey(product.uuid());
  }

  public boolean addProduct(Product product, boolean ignoreProductUUID) {
    boolean addedProduct;

    if (ignoreProductUUID) {
      Product clone = cloneProductWithNewID(product);
      productMap.put(clone.uuid(), clone);
      addedProduct = true;
    } else {
      if (productMap.containsKey(product.uuid())) {
        addedProduct = false;
      } else {
        productMap.put(product.uuid(), product);
        addedProduct = true;
      }
    }

    if (addedProduct) {
      isProductListValid = false;
    }

    return addedProduct;
  }

  public void addAllProducts(List<Product> products, boolean ignoreProductUUID) {
    boolean addedProduct = false;

    for (Product p : products) {
      if (addProduct(p, ignoreProductUUID)) {
        addedProduct = true;
      }
    }

    if (addedProduct) {
      isProductListValid = false;
    }
  }

  public boolean updateProduct(UUID uuid, Product product) {
    if (!productMap.containsKey(uuid)) {
      return false;
    }
    isProductListValid = false;
    productMap.put(uuid, cloneProductWithNewID(product));
    return true;
  }

  public int getProductCount() {
    return this.productMap.size();
  }

  public Product getProductAt(int at) {
    ensureListValid();

    return this.productList.get(at);
  }

  public Optional<Product> getProductWithUUID(UUID uuid) {
    return Optional.ofNullable(productMap.get(uuid));
  }

  private void ensureListValid() {
    if (this.productList == null) {
      this.productList = new ArrayList<>();
    }

    if (!isProductListValid) {
      this.productList.clear();

      productList.addAll(productMap.values());

      productList.sort((a, b) -> a.name().compareTo(b.name()));
      isProductListValid = true;
    }
  }

  private Product cloneProductWithNewID(Product p) {
    return new Product(UUID.randomUUID(), p.name(), p.price(), p.description(), p.inStock());
  }
}
