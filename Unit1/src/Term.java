import java.util.HashSet;
import java.util.Iterator;

public class Term {
    private final HashSet<Power> powers;
    private boolean positive;

    public Term(boolean positive) {
        this.powers = new HashSet<>();
        this.positive = positive;
    }

    public void addPower(Power power) {
        this.powers.add(power);
    }

    public void alterPositive() {
        this.positive = !this.positive;
    }

    public Poly toPoly() {
        Iterator<Power> iter = this.powers.iterator();
        Poly poly = iter.next().toPoly();
        while (iter.hasNext()) {
            poly = poly.mulPoly(iter.next().toPoly());
        }
        if (!positive) {
            poly.negate();
        }
        return poly;
    }

    public Unit toUnit() {
        Poly poly = this.toPoly();
        return poly.getUnits().iterator().next();
    }

    public HashSet<Power> getPowers() {
        return this.powers;
    }
}
