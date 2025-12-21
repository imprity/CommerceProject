package commerce;

@FunctionalInterface
public interface Menu {
  Menu show(CommerceSystem cs, IO io);
}
