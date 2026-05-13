import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Alphabet implements Factor {

    public Alphabet() {}

    public Poly toPoly() {
        Unit unit = new Unit();
        unit.setUnit(BigInteger.ONE, 1, new HashMap<>(), new HashMap<>());
        ArrayList<Unit> units = new ArrayList<Unit>();
        units.add(unit);
        return new Poly(units);
    }

}
