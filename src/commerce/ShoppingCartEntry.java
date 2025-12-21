package commerce;

import java.util.UUID;

public record ShoppingCartEntry(UUID productUUID, long orderAmount) {}
