import java.util.HashSet;
import java.util.Iterator;

public class Expr implements Factor {
    private final HashSet<Term> terms;

    public Expr() {
        this.terms = new HashSet<>();
    }

    public void addTerm(Term term) {
        this.terms.add(term);
    }

    public Poly toPoly() {
        Iterator<Term> iter = this.terms.iterator();
        Poly poly = iter.next().toPoly();
        while (iter.hasNext()) {
            poly = poly.addPloy(iter.next().toPoly());
        }
        return poly;
    }

}
