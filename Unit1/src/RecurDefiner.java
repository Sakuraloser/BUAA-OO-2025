import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RecurDefiner {

    private static String name = "f";
    private static ArrayList<String> params = new ArrayList<>();
    private static HashMap<Integer, String> initials = new HashMap<>();
    private static String recurExpr = "";

    public static void addMember(String def) {
        Pattern pattern = Pattern.compile("f\\{([\\dn]+)}");
        Matcher matcher = pattern.matcher(def);
        String index = "";
        if (matcher.find()) {
            index = matcher.group(1);
        }
        if (index.equals("n")) {
            addRecurExpr(def);
        } else {
            addInitial(def);
        }
    }

    public static void addInitial(String def) {
        Pattern pattern = Pattern.compile("f\\{(\\d+)}\\(([^,]+)(?:,([^$]+))?\\)=(.+)");
        Matcher matcher = pattern.matcher(def);
        if (matcher.matches()) {
            if (params.isEmpty()) {
                String x = matcher.group(2);
                String y = matcher.group(3);
                params.add(x);
                if (!(y == null)) {
                    params.add(y);
                }
            }
            Integer index = Integer.parseInt(matcher.group(1));
            String expression = matcher.group(4);
            initials.put(index, expression);
        }
    }

    public static void addRecurExpr(String def) {
        Pattern patternRecur = Pattern.compile("=(.+)");
        Matcher matcher = patternRecur.matcher(def);
        if (matcher.find()) {
            recurExpr = matcher.group(1);
        }
    }

    public static String callRecurFunc(int n, ArrayList<Factor> actualParams) {
        if (n < 2) {
            return addParams(actualParams, initials.get(n));
        } else {
            String recur = addParams(actualParams, recurExpr);
            recur = recur.replaceAll("n-1", String.valueOf(n - 1));
            recur = recur.replaceAll("n-2", String.valueOf(n - 2));
            return recur;
        }
    }

    private static String addParams(ArrayList<Factor> actualParams, String expr) {
        String s = expr;
        if (params.size() == 1) {
            String actualParam = "(" + actualParams.get(0).toPoly().toString() + ")";
            s = s.replaceAll(params.get(0), actualParam);
        } else {
            if (params.get(0).equals("x")) {
                s = s.replaceAll(params.get(0),
                        "(" + actualParams.get(0).toPoly().toString() + ")");
                s = s.replaceAll(params.get(1),
                        "(" + actualParams.get(1).toPoly().toString() + ")");
            } else {
                s = s.replaceAll(params.get(1),
                        "(" + actualParams.get(1).toPoly().toString() + ")");
                s = s.replaceAll(params.get(0),
                        "(" + actualParams.get(0).toPoly().toString() + ")");
            }
        }
        return s;
    }
}
