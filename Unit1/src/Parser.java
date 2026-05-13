import java.math.BigInteger;
import java.util.ArrayList;

public class Parser {
    private final Lexer lexer;
    private boolean positive;

    public Parser(Lexer lexer) {
        this.lexer = lexer;
        this.positive = true;
    }

    public Expr parseExpr() {
        Expr expr = new Expr();
        positive = true;
        if (lexer.peek().equals("-")) {
            lexer.next();
            positive = false;
        } else if (lexer.peek().equals("+")) {
            lexer.next();
        }
        expr.addTerm(parseTerm(positive));
        
        while (lexer.peek().equals("+") || lexer.peek().equals("-")) {
            positive = lexer.peek().equals("+");
            lexer.next();
            expr.addTerm(parseTerm(positive));
        }
        return expr;
    }

    public Term parseTerm(boolean positive) {
        Term term = new Term(positive);
        term.addPower(parsePower());
        
        while (lexer.peek().equals("*")) {
            lexer.next();
            if (lexer.peek().equals("-")) {
                term.alterPositive();
                lexer.next();
            } else if (lexer.peek().equals("+")) {
                lexer.next();
            }
            term.addPower(parsePower());
        }
        return term;
    }

    public Power parsePower() {
        Power power = new Power(parseFactor());

        while (lexer.peek().equals("^")) {
            while (!Character.isDigit(lexer.peek().charAt(0))) {
                lexer.next();
            }
            power.setPow(Integer.parseInt(lexer.peek()));
            lexer.next();
        }
        return power;
    }

    public Factor parseFactor() {
        if (lexer.peek().equals("(")) {
            lexer.next();
            Factor expr = parseExpr();
            lexer.next();
            return expr;
        } else if (Character.isDigit(lexer.peek().charAt(0))) {
            BigInteger num = new BigInteger(lexer.peek());
            lexer.next();
            return new Number(num);
        } else if (Character.isAlphabetic(lexer.peek().charAt(0))) {
            if (lexer.peek().equals("sin") || lexer.peek().equals("cos")) {
                return parseSinCos(lexer.peek());
            } else if (lexer.peek().equals("f")) {
                return parseRecurFunc();
            } else if (lexer.peek().equals("g") || lexer.peek().equals("h")) {
                return parseNormalFunc();
            } else if (lexer.peek().equals("dx")) {
                Factor factor = parseDerivative();
                lexer.next();
                return factor;
            } else {
                lexer.next();
                return new Alphabet();
            }
        } else {
            lexer.next();
            return null;
        }
    }

    public Factor parseSinCos(String type) {
        lexer.next();
        Factor inside = parseFactor();
        if (type.equals("sin")) {
            return new Sin(inside);
        } else {
            return  new Cos(inside);
        }
    }

    public Factor parseRecurFunc() {
        int index = 0;
        while (!Character.isDigit(lexer.peek().charAt(0))) {
            lexer.next();
        }
        index = Integer.parseInt(lexer.peek());
        for (int i = 0; i < 3; i++) {
            lexer.next();
        }
        ArrayList<Factor> actualParams = new ArrayList<>();
        actualParams.add(parseExpr());
        while (lexer.peek().equals(",")) {
            lexer.next();
            actualParams.add(parseExpr());
        }
        lexer.next();
        return new RecurFunction(index, actualParams);
    }

    public Factor parseNormalFunc() {
        String funcName;
        funcName = lexer.peek();
        lexer.next();
        lexer.next();
        ArrayList<Factor> actualParams = new ArrayList<>();
        actualParams.add(parseExpr());
        while (lexer.peek().equals(",")) {
            lexer.next();
            actualParams.add(parseExpr());
        }
        lexer.next();
        return new NormalFunction(funcName, actualParams);
    }

    public Factor parseDerivative() {
        lexer.next();
        lexer.next();
        return new Derivative(parseExpr());
    }

}
