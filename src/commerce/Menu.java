package commerce;

/** UI 를 위한 interface 입니다. */
@FunctionalInterface
public interface Menu {
  /**
   * 메뉴 UI를 보여줍니다. 그리고 다음으로 넘어걸 메뉴를 넘겨줍니다. 종료를 원할시 null을 돌려주면 됩니다.
   *
   * @param cs UI가 요청에 따라 실제 구매, 장바구니 변경등, business logic을 처리해줄 CommerceSystem.
   * @param io UI가 user와 소통하기위한 IO
   * @return 다음 으로 보여줄 메뉴. 종료를 원한다면 null
   */
  Menu show(CommerceSystem cs, IO io);
}
