package commerce;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Util {
    private static final Pattern INT_PATTERN = Pattern.compile("[-+]?[0-9]+");

    public static boolean isStringInteger(String str) {
        Matcher m = INT_PATTERN.matcher(str);
        return m.matches();
    }
}
