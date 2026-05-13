import java.util.ArrayList;

public class NormalFunction implements Factor {

    private String func;
    private Expr expr;

    public NormalFunction(String funcName, ArrayList<Factor> actualParams) {
        this.func = NormalDefiner.callNormalFunc(funcName, actualParams);
        this.expr = setExpr();
    }

    public Expr setExpr() {
        Lexer lexer = new Lexer(func);
        Parser parser = new Parser(lexer);
        return parser.parseExpr();
    }

    public Poly toPoly() {
        return expr.toPoly();
    }
}
