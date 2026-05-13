import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Sin implements Factor {

    private Factor factor;

    public Sin(Factor factor) {
        this.factor = factor;
    }

    public Factor getFactor() {
        return factor;
    }

    public Poly toPoly() {
        Poly poly = factor.toPoly();
        HashMap<Poly, Integer> sinMap = new HashMap<>();
        sinMap.put(poly, 1);
        Unit unit = new Unit();
        unit.setUnit(BigInteger.ONE, 0, sinMap, new HashMap<>());
        ArrayList<Unit> units = new ArrayList<>();
        units.add(unit);
        return new Poly(units);
    }

    public boolean insideEquals(Sin sin, Cos cos) {
        if (cos == null) {
            return this.factor.toPoly().equals(sin.factor.toPoly());
        } else {
            return this.factor.toPoly().equals(cos.getFactor().toPoly());
        }
    }

    public String insideToString() {
        return factor.toPoly().toString();
    }

}
