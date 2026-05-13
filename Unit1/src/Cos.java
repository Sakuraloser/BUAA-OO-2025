import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Cos implements Factor {

    private Factor factor;

    public Cos(Factor factor) {
        this.factor = factor;
    }

    public Factor getFactor() {
        return factor;
    }

    public Poly toPoly() {
        Poly poly = factor.toPoly();
        HashMap<Poly, Integer> cosMap = new HashMap<>();
        cosMap.put(poly, 1);
        Unit unit = new Unit();
        unit.setUnit(BigInteger.ONE, 0, new HashMap<>(), cosMap);
        ArrayList<Unit> units = new ArrayList<>();
        units.add(unit);
        return new Poly(units);
    }

    public boolean insideEquals(Sin sin, Cos cos) {
        if (cos == null) {
            return this.factor.toPoly().equals(sin.getFactor().toPoly());
        } else {
            return this.factor.toPoly().equals(cos.factor.toPoly());
        }
    }

    public String insideToString() {
        return factor.toPoly().toString();
    }
}
