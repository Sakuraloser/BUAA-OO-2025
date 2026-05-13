import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NormalDefiner {

    private static HashMap<String, ArrayList<String>> paramMap = new HashMap<>();
    private static HashMap<String, String> exprMap = new HashMap<>();

    public static void addNormalFunc(String def) {
        Pattern pattern = Pattern.compile("([gh])\\(([^,]+)(?:,([^$]+))?\\)=(.+)");
        Matcher matcher = pattern.matcher(def);
        if (matcher.matches()) {
            String name = matcher.group(1);
            String var1 = matcher.group(2);
            String var2 = matcher.group(3);
            ArrayList<String> params = new ArrayList<>();
            params.add(var1);
            if (var2 != null) {
                params.add(var2);
            }
            paramMap.put(name, params);
            String expr = matcher.group(4);
            exprMap.put(name, expr);
        }
    }

    public static String callNormalFunc(String name, ArrayList<Factor> actualParams) {
        if (paramMap.containsKey(name)) {
            String expr = exprMap.get(name);
            ArrayList<String> params = paramMap.get(name);
            return addParams(params, actualParams, expr);
        }
        return null;
    }

    private static String addParams(ArrayList<String> params,
                                    ArrayList<Factor> actualParams, String expr) {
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
