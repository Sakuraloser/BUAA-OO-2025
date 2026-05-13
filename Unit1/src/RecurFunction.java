import java.util.ArrayList;

public class RecurFunction implements Factor {

    private String newFunc;
    private Expr expr;

    public RecurFunction(int index, ArrayList<Factor> params) {
        this.newFunc = RecurDefiner.callRecurFunc(index, params);
        this.expr = setExpr();
    }

    public Expr setExpr() {
        Lexer lexer = new Lexer(newFunc);
        Parser parser = new Parser(lexer);
        return parser.parseExpr();
    }

    public Poly toPoly() {
        return expr.toPoly();
    }
}
