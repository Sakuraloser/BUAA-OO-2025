import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Number implements Factor {
    private final BigInteger num;
    private Poly poly;

    public Number(BigInteger num) {
        this.num = num;
    }

    public Poly toPoly() {
        Unit unit = new Unit();
        unit.setUnit(num, 0, new HashMap<>(), new HashMap<>());
        ArrayList<Unit> units = new ArrayList<>();
        units.add(unit);
        return new Poly(units);
    }
}
