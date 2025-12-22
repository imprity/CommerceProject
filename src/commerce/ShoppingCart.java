package commerce;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class ShoppingCart {
  private final Map<UUID, ShoppingCartEntry> entryMap = new HashMap<>();

  public boolean doesProductExist(UUID uuid) {
    return entryMap.containsKey(uuid);
  }

  public boolean doesProductExist(Product product) {
    return entryMap.containsKey(product.uuid());
  }

  public Optional<ShoppingCartEntry> getEntryForProduct(UUID uuid) {
    return Optional.ofNullable(entryMap.get(uuid));
  }

  public Optional<ShoppingCartEntry> getEntryForProduct(Product product) {
    return getEntryForProduct(product.uuid());
  }

  public void putProduct(UUID productUUID, long amount, boolean addToExistingAmount) {
    if (entryMap.containsKey(productUUID)) {
      ShoppingCartEntry entry = entryMap.get(productUUID);
      if (addToExistingAmount) {
        amount += entry.orderAmount();
      }
      entryMap.put(productUUID, new ShoppingCartEntry(entry.productUUID(), amount));
    } else {
      ShoppingCartEntry entry = new ShoppingCartEntry(productUUID, amount);
      entryMap.put(productUUID, entry);
    }
  }

  public void putProduct(Product product, long amount, boolean addToExistingAmount) {
    putProduct(product.uuid(), amount, addToExistingAmount);
  }

  public void clear() {
    entryMap.clear();
  }

  /**
   * 이 UUID를 가진 상품을 갖고있는 장바구니 품목을 삭제 합니다. 삭제 성공시 true를 반환합니다.
   *
   * @return 삭제 성공시 true 반환.
   */
  public boolean deleteEntry(UUID productUUID) {
    if (!entryMap.containsKey(productUUID)) {
      return false;
    }
    entryMap.remove(productUUID);
    return true;
  }

  /**
   * 이 UUID를 가진 상품을 갖고있는 장바구니 품목을 삭제 합니다. 삭제 성공시 true를 반환합니다.
   *
   * @return 삭제 성공시 true 반환.
   */
  public boolean deleteEntry(Product product) {
    return deleteEntry(product.uuid());
  }

  public Collection<ShoppingCartEntry> getEntries() {
    return Collections.unmodifiableCollection(entryMap.values());
  }
}
