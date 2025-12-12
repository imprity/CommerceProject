import java.util.regex.Pattern;
import java.util.regex.Matcher;

class Util {
    private static final Pattern INT_PATTERN = Pattern.compile("[-+]?[0-9]+");

    static boolean isStringInteger(String str) {
        Matcher m = INT_PATTERN.matcher(str);
        return m.matches();
    }
}
