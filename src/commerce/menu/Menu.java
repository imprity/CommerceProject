package commerce.menu;

import commerce.IO;

public abstract class Menu {
    protected final IO io;

    protected Menu(IO io) {
        this.io = io;
    }

    abstract public Menu show();
}
