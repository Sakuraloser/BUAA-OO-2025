import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

public class Poly {

    private ArrayList<Unit> units;

    public Poly(ArrayList<Unit> units) {
        this.units = units;
    }

    public ArrayList<Unit> getUnits() {
        return this.units;
    }

    public Poly addPloy(Poly another) {
        ArrayList<Unit> sumUnits = new ArrayList<>(this.units);
        for (Unit anotherUnit : another.units) {
            boolean found = false;
            for (Unit thisUnit : sumUnits) {
                if (thisUnit.equals(anotherUnit)) {
                    thisUnit.addUnit(anotherUnit);
                    found = true;
                    break;
                }
            }
            if (!found) {
                sumUnits.add(anotherUnit.deepClone(anotherUnit));
            }
        }
        Poly sum = new Poly(sumUnits);
        return sum;
    }

    public Poly mergeTriangle(Poly poly) {
        Unit unit = new Unit();
        if (poly.units.size() > 1) {
            boolean isMerged = false;
            do {
                isMerged = false;
                for (int i = 0; i < poly.units.size() - 1; i++) {
                    for (int j = 0; j < poly.units.size(); j++) {
                        if (i == j) {
                            continue;
                        } else {
                            ArrayList<Unit> newUnits =
                                    unit.mergeTriangle(poly.units.get(i), poly.units.get(j));
                            if (newUnits != null) {
                                isMerged = true;
                                if (i > j) {
                                    poly.units.remove(i);
                                    poly.units.remove(j);
                                } else {
                                    poly.units.remove(j);
                                    poly.units.remove(i);
                                }
                                poly.units.addAll(newUnits);
                                break;
                            }
                        }
                    }
                    if (isMerged) {
                        break;
                    }
                }
            } while (isMerged);
        }
        return poly;
    }

    public Poly mulPoly(Poly another) {
        Poly product = new Poly(new ArrayList<>());
        for (Unit thisUnit : this.units) {
            for (Unit anotherUnit : another.units) {
                ArrayList<Unit> addend = new ArrayList<>();
                addend.add(thisUnit.mulUnit(anotherUnit));
                product = product.addPloy(new Poly(addend));
            }
        }
        return product;
    }

    public Poly powPoly(int n) {
        if (n == 0) {
            Unit unit = new Unit();
            unit.setUnit(BigInteger.ONE, 0, new HashMap<>(), new HashMap<>());
            ArrayList<Unit> units = new ArrayList<>();
            units.add(unit);
            return new Poly(units);
        } else {
            Poly result = deepClone(this);
            for (int i = 1; i < n; i++) {
                result = result.mulPoly(this);
            }
            return result;
        }
    }

    public Poly differentiatePoly() {
        ArrayList<Unit> diffUnits = new ArrayList<>();
        for (Unit unit : this.units) {
            diffUnits.addAll(unit.differentiateUnit().units);
        }
        return new Poly(diffUnits);
    }

    public void negate() {
        units.forEach(Unit::negate);
    }

    public Poly deepClone(Poly poly) {
        ArrayList<Unit> deepClonedUnits = new ArrayList<>();
        for (Unit unit: poly.units) {
            deepClonedUnits.add(unit.deepClone(unit));
        }
        return new Poly(deepClonedUnits);
    }

    public String toString() {
        units.sort(Comparator.comparingInt(Unit::getVarExp).reversed());
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Unit unit: this.units) {
            String unitStr = unit.toString();
            if (!unitStr.isEmpty()) {
                if (!first) {
                    if (!unitStr.startsWith("-")) {
                        sb.append("+").append(unitStr);
                    } else {
                        sb.append(unitStr);
                    }
                } else {
                    sb.append(unitStr);
                    first = false;
                }
            }
        }
        String output = sb.toString();
        if (output.isEmpty()) {
            return "0";
        } else {
            return output;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof Poly)) {
            return false;
        }
        Poly poly = (Poly) obj;
        return Objects.equals(toString(), poly.toString());
    }

    @Override
    public int hashCode() {
        return Objects.hash(toString());
    }

}
