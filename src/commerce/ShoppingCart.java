package commerce;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class ShoppingCart {
  private final Map<UUID, ShoppingCartEntry> entryMap = new HashMap<>();

  public void putProduct(UUID productUUID, long amount) {
    if (entryMap.containsKey(productUUID)) {
      ShoppingCartEntry entry = entryMap.get(productUUID);
      entryMap.put(
          productUUID, new ShoppingCartEntry(entry.productUUID(), entry.orderAmount() + amount));
    } else {
      ShoppingCartEntry entry = new ShoppingCartEntry(productUUID, amount);
      entryMap.put(productUUID, entry);
    }
  }

  public void putProduct(Product product, long amount) {
    putProduct(product.uuid(), amount);
  }

  public Collection<ShoppingCartEntry> getEntries() {
    return Collections.unmodifiableCollection(entryMap.values());
  }
}
