import java.util.Scanner;

public class InputHandler {

    private final Scanner scanner;

    public InputHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public String separate() {
        int normalFuncNum = Integer.parseInt(scanner.nextLine());
        while (normalFuncNum > 0) {
            normalFuncNum--;
            NormalDefiner.addNormalFunc(handle(scanner.nextLine()));
        }
        int recurFuncNum = Integer.parseInt(scanner.nextLine());
        if (recurFuncNum > 0) {
            for (int i = 0; i < 3; i++) {
                RecurDefiner.addMember(handle(scanner.nextLine()));
            }
        }
        return scanner.nextLine();
    }

    public String handle(String input) {
        StringBuilder sb = new StringBuilder();
        int pos = 0;
        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (c == ' ' || c == '\t') {
                pos++;
            } else if (c == '+' || c == '-') {
                boolean isPositive = (c == '+');
                pos++;
                while (input.charAt(pos) == ' ' || input.charAt(pos) == '\t') {
                    pos++;
                }
                while (input.charAt(pos) == '+' || input.charAt(pos) == '-') {
                    isPositive = isPositive ^ (input.charAt(pos) == '-');
                    pos++;
                    while (input.charAt(pos) == ' ' || input.charAt(pos) == '\t') {
                        pos++;
                    }
                }
                if (isPositive) {
                    sb.append('+');
                } else {
                    sb.append('-');
                }
            } else {
                sb.append(c);
                pos++;
            }
        }
        return sb.toString();
    }
}
