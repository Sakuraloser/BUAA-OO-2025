import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Unit {

    private BigInteger coe;
    private Integer varExp;
    private HashMap<Poly, Integer> sinMap;
    private HashMap<Poly, Integer> cosMap;

    public Unit() {
        this.coe = BigInteger.ZERO;
        this.varExp = 0;
        this.sinMap = new HashMap<>();
        this.cosMap = new HashMap<>();
    }

    public void setUnit(BigInteger coe, Integer varExp,
                HashMap<Poly, Integer> sinMap, HashMap<Poly, Integer> cosMap) {
        this.coe = coe;
        this.varExp = varExp;
        this.sinMap = sinMap;
        this.cosMap = cosMap;
    }

    public Integer getVarExp() {
        return varExp;
    }

    public Unit deepClone(Unit unit) {
        Unit newUnit = new Unit();
        newUnit.setUnit(unit.coe, unit.varExp,
                new HashMap<>(unit.sinMap), new HashMap<>(unit.cosMap));
        return newUnit;
    }

    public void addUnit(Unit another) {
        this.coe = this.coe.add(another.coe);
    }

    public ArrayList<Unit> mergeTriangle(Unit unit1, Unit unit2) {

        Term term1 = recoverTerm(unit1);
        Term term2 = recoverTerm(unit2);

        BigInteger coe1 = unit1.coe;
        BigInteger coe2 = unit2.coe;

        HashSet<Power> powers1 = new HashSet<>(term1.getPowers());
        HashSet<Power> powers2 = new HashSet<>(term2.getPowers());

        HashSet<Power> sharedPowers = new HashSet<>();
        HashSet<Power> diffPowers1 = new HashSet<>();
        HashSet<Power> diffPowers2 = new HashSet<>(powers2);

        findDiff(powers1, powers2, sharedPowers, diffPowers1, diffPowers2);

        if (isSquareSum(diffPowers1, diffPowers2)) {
            return mergeSquareSum(unit1, unit2, sharedPowers, diffPowers1);
        } else if (isSquareSub(coe1, coe2, diffPowers1, diffPowers2)) {
            return mergeTriangleSub(unit1, unit2, sharedPowers, diffPowers1, diffPowers2);
        } else {
            return null;
        }
    }

    private ArrayList<Unit> mergeSquareSum(Unit unit1, Unit unit2, HashSet<Power> sharedPowers,
                                           HashSet<Power> diffPowers1) {
        BigInteger coe1 = unit1.coe;
        BigInteger coe2 = unit2.coe;
        if (coe1.signum() == coe2.signum()) {
            return addSquare(unit1, unit2, sharedPowers);
        } else if (coe1.abs().equals(coe2.abs())) {
            return subSquare(coe1, sharedPowers, diffPowers1);
        } else {
            ArrayList<Unit> units = new ArrayList<>();
            units.add(unit1);
            units.add(unit2);
            return units;
        }
    }

    private ArrayList<Unit> addSquare(Unit unit1, Unit unit2, HashSet<Power> sharedPowers) {
        BigInteger coe1 = unit1.coe;
        BigInteger coe2 = unit2.coe;
        BigInteger sharedCoe = coe1.abs().min(coe2.abs());
        Term sharedTerm = new Term(coe1.signum() == 1);
        Power numberPower = new Power(new Number(sharedCoe));
        sharedTerm.addPower(numberPower);
        for (Power power : sharedPowers) {
            sharedTerm.addPower(power);
        }
        Unit sharedUnit = sharedTerm.toUnit();
        ArrayList<Unit> units = new ArrayList<>();
        units.add(sharedUnit);
        Unit diffUnit = null;
        if (!coe1.equals(sharedCoe)) {
            unit1.coe = coe1.abs().subtract(sharedCoe);
            diffUnit = unit1;
        } else if (!coe2.equals(sharedCoe)) {
            unit2.coe = coe2.abs().subtract(sharedCoe);
            diffUnit = unit2;
        }
        if (diffUnit != null) {
            units.add(diffUnit);
        }
        return units;
    }

    private ArrayList<Unit> subSquare(BigInteger coe1,
                                      HashSet<Power> sharedPowers, HashSet<Power> diffPowers1) {
        BigInteger sharedCoe;
        Factor factor1 = diffPowers1.iterator().next().getFactor();
        String inside;
        if (factor1 instanceof Sin) {
            sharedCoe = coe1.negate();
            inside = ((Sin) factor1).insideToString();
        } else {
            sharedCoe = coe1;
            inside = ((Cos) factor1).insideToString();
        }
        inside = "cos((2*(" + inside + ")))";
        Lexer lexer = new Lexer(inside);
        Parser parser = new Parser(lexer);
        Power powerCos = parser.parsePower();
        Term term = new Term(sharedCoe.signum() == 1);
        term.addPower(new Power(new Number(sharedCoe.abs())));
        for (Power power : sharedPowers) {
            term.addPower(power);
        }
        term.addPower(powerCos);
        Unit sharedUnit = term.toUnit();
        ArrayList<Unit> units = new ArrayList<>();
        units.add(sharedUnit);
        return units;
    }

    private boolean isSquareSum(HashSet<Power> diffPowers1, HashSet<Power> diffPowers2) {
        int size1 = diffPowers1.size();
        int size2 = diffPowers2.size();

        if (size1 == 1 && size2 == 1) {
            Power power1 = diffPowers1.iterator().next();
            Power power2 = diffPowers2.iterator().next();

            boolean isSquare = (power1.getPow() == 2 && power2.getPow() == 2);
            Factor factor1 = power1.getFactor();
            Factor factor2 = power2.getFactor();
            boolean isSinCos = ((factor1 instanceof Sin) && (factor2 instanceof Cos));
            boolean isCosSin = ((factor1 instanceof Cos) && (factor2 instanceof Sin));

            if (isSquare && (isSinCos || isCosSin)) {
                if (isSinCos) {
                    return ((Sin) factor1).insideEquals(null, (Cos) factor2);
                } else {
                    return ((Cos) factor1).insideEquals((Sin) factor2, null);
                }
            } else {
                return false;
            }

        } else {
            return false;
        }
    }

    public ArrayList<Unit> mergeTriangleSub(Unit unit1, Unit unit2,
                                            HashSet<Power> sharedPowers, HashSet<Power> diffPowers1,
                                            HashSet<Power> diffPowers2) {
        int size1 = diffPowers1.size();
        BigInteger sharedCoe;
        Power sharedPower = new Power(null);
        if (size1 == 1) {
            sharedCoe = unit2.coe;
            Factor factor = diffPowers1.iterator().next().getFactor();
            if (factor instanceof Sin) {
                Factor inside = ((Sin) factor).getFactor();
                sharedPower = new Power(new Cos(inside));
                sharedPower.setPow(2);
            } else {
                Factor inside = ((Cos) factor).getFactor();
                sharedPower = new Power(new Sin(inside));
                sharedPower.setPow(2);
            }
        } else {
            sharedCoe = unit1.coe;
            Factor factor = diffPowers2.iterator().next().getFactor();
            if (factor instanceof Sin) {
                Factor inside = ((Sin) factor).getFactor();
                sharedPower = new Power(new Cos(inside));
                sharedPower.setPow(2);
            } else {
                Factor inside = ((Cos) factor).getFactor();
                sharedPower = new Power(new Sin(inside));
                sharedPower.setPow(2);
            }
        }
        Term sharedTerm = new Term(true);
        sharedTerm.addPower(new Power(new Number(sharedCoe)));
        for (Power power : sharedPowers) {
            sharedTerm.addPower(power);
        }
        sharedTerm.addPower(sharedPower);
        ArrayList<Unit> units = new ArrayList<>();
        units.add(sharedTerm.toUnit());
        return units;
    }

    private boolean isSquareSub(BigInteger coe1, BigInteger coe2,
                                HashSet<Power> diffPowers1, HashSet<Power> diffPowers2) {
        int size1 = diffPowers1.size();
        int size2 = diffPowers2.size();

        if (size1 + size2 == 1 && coe1.equals(coe2.negate())) {
            if (size1 == 1) {
                Factor factor1 = diffPowers1.iterator().next().getFactor();
                boolean isTriangle = factor1 instanceof Sin || factor1 instanceof Cos;
                boolean isSquare = diffPowers1.iterator().next().getPow() == 2;
                return isTriangle && isSquare;
            } else {
                Factor factor2 = diffPowers2.iterator().next().getFactor();
                boolean isTriangle = factor2 instanceof Sin || factor2 instanceof Cos;
                boolean isSquare = diffPowers2.iterator().next().getPow() == 2;
                return isTriangle && isSquare;
            }
        } else {
            return false;
        }
    }

    private Term recoverTerm(Unit unit) {
        Unit cloneUnit = this.deepClone(unit);
        cloneUnit.coe = BigInteger.ONE;
        String string = cloneUnit.toString();
        if (string.isEmpty()) {
            string = "0";
        }
        Lexer lexer = new Lexer(string);
        Parser parser = new Parser(lexer);
        Term term =  parser.parseTerm(true);
        HashSet<Power> powers = term.getPowers();
        if (powers.size() == 1 && powers.iterator().next().getFactor() instanceof Number) {
            return new Term(true);
        }
        return term;
    }

    private void findDiff(HashSet<Power> powers1, HashSet<Power> powers2,
                          HashSet<Power> sharedPowers, HashSet<Power> diffPowers1,
                          HashSet<Power> diffPowers2) {
        if (powers2.isEmpty()) {
            diffPowers1.addAll(powers1);
        } else {
            for (Power power1 : powers1) {
                for (Power power2 : powers2) {
                    if (power1.factorEquals(power2)) {
                        int pow1 = power1.getPow();
                        int pow2 = power2.getPow();
                        int sharedPow = Math.min(pow1, pow2);

                        Power sharedPower = new Power(power1.getFactor());
                        sharedPower.setPow(sharedPow);
                        sharedPowers.add(sharedPower);

                        if (pow1 > sharedPow) {
                            Power diffPower1 = new Power(power1.getFactor());
                            diffPower1.setPow(pow1 - sharedPow);
                            diffPowers1.add(diffPower1);
                        } else {
                            diffPowers2.remove(power2);
                            if (pow2 > sharedPow) {
                                Power diffPower2 = new Power(power2.getFactor());
                                diffPower2.setPow(pow2 - sharedPow);
                                diffPowers2.add(diffPower2);
                            }
                        }
                    } else {
                        diffPowers1.add(power1);
                    }
                }
            }
        }
    }

    public Unit mulUnit(Unit another) {
        Unit product = new Unit();
        product.coe = this.coe.multiply(another.coe);
        product.varExp = this.varExp + another.varExp;
        mulMap(this.sinMap, another.sinMap, product.sinMap);
        mulMap(this.cosMap, another.cosMap, product.cosMap);
        return product.DoubleSin();
    }
    
    private void mulMap(HashMap<Poly, Integer> map1, HashMap<Poly, Integer> map2,
                        HashMap<Poly, Integer> productMap) {
        for (Poly key : map1.keySet()) {
            if (map2.containsKey(key)) {
                productMap.put(key, map1.get(key) + map2.get(key));
            } else {
                productMap.put(key, map1.get(key));
            }
        }
        for (Poly key : map2.keySet()) {
            if (!productMap.containsKey(key)) {
                productMap.put(key, map2.get(key));
            }
        }
    }

    private Unit DoubleSin() {
        boolean isMerged = true;
        Unit newUnit = deepClone(this);
        while (isMerged) {
            isMerged = false;
            for (HashMap.Entry<Poly, Integer> sin : this.sinMap.entrySet()) {
                for (HashMap.Entry<Poly, Integer> cos : this.cosMap.entrySet()) {
                    Integer pow = sin.getValue();
                    boolean mergeable = sin.getKey().equals(cos.getKey()) &&
                            Objects.equals(sin.getValue(), cos.getValue()) &&
                            this.coe.mod(BigInteger.valueOf(2).pow(pow)).equals(BigInteger.ZERO);
                    if (mergeable) {
                        isMerged = true;
                        newUnit.coe = newUnit.coe.divide(BigInteger.valueOf(2));
                        String doubleInside = "2*(" + sin.getKey() + ")";
                        Lexer lexer = new Lexer(doubleInside);
                        Parser parser = new Parser(lexer);
                        Expr expr = parser.parseExpr();
                        Poly doublePoly = expr.toPoly();
                        if (newUnit.sinMap.containsKey(doublePoly)) {
                            newUnit.sinMap.put(doublePoly, this.sinMap.get(doublePoly) + pow);
                        } else {
                            newUnit.sinMap.put(doublePoly, pow);
                        }
                        newUnit.sinMap.remove(sin.getKey());
                        newUnit.cosMap.remove(cos.getKey());
                        break;
                    }
                }
            }
            this.setUnit(newUnit.coe, newUnit.varExp, newUnit.sinMap, newUnit.cosMap);
        }
        return newUnit;
    }

    public Poly differentiateUnit() {
        ArrayList<Unit> diffUnits = new ArrayList<>();
        boolean isNumber = (this.varExp == 0 && this.sinMap.isEmpty() && this.cosMap.isEmpty());
        if (isNumber) {
            diffUnits.add(new Unit());
        } else {
            if (this.varExp > 0) {
                Unit diffUnit = deepClone(this);
                diffUnit.coe = diffUnit.coe.multiply(BigInteger.valueOf(this.varExp));
                diffUnit.varExp = diffUnit.varExp - 1;
                diffUnits.add(diffUnit);
            }
            for (Poly sinKey : this.sinMap.keySet()) {
                Unit diffUnit = deepClone(this);
                int pow = this.sinMap.get(sinKey);
                diffUnit.coe = diffUnit.coe.multiply(BigInteger.valueOf(pow));
                if (pow == 1) {
                    diffUnit.sinMap.remove(sinKey);
                } else {
                    diffUnit.sinMap.put(sinKey, pow - 1);
                }
                if (!diffUnit.cosMap.containsKey(sinKey)) {
                    diffUnit.cosMap.put(sinKey, 1);
                } else {
                    diffUnit.cosMap.put(sinKey, diffUnit.cosMap.get(sinKey) + 1);
                }
                ArrayList<Unit> tempUnits = new ArrayList<>();
                tempUnits.add(diffUnit);
                Poly diffSin = (new Poly(tempUnits)).mulPoly(sinKey.differentiatePoly());
                diffUnits.addAll(diffSin.getUnits());
            }
            for (Poly cosKey : this.cosMap.keySet()) {
                Unit diffUnit = deepClone(this);
                diffUnit.negate();
                int pow = this.cosMap.get(cosKey);
                diffUnit.coe = diffUnit.coe.multiply(BigInteger.valueOf(pow));
                if (pow == 1) {
                    diffUnit.cosMap.remove(cosKey);
                } else {
                    diffUnit.cosMap.put(cosKey, pow - 1);
                }
                if (!diffUnit.sinMap.containsKey(cosKey)) {
                    diffUnit.sinMap.put(cosKey, 1);
                } else {
                    diffUnit.sinMap.put(cosKey, diffUnit.cosMap.get(cosKey) + 1);
                }
                ArrayList<Unit> tempUnits = new ArrayList<>();
                tempUnits.add(diffUnit);
                Poly diffCos = (new Poly(tempUnits)).mulPoly(cosKey.differentiatePoly());
                diffUnits.addAll(diffCos.getUnits());
            }
        }
        return new Poly(diffUnits);
    }

    public boolean equals(Unit another) {
        if (!Objects.equals(this.varExp, another.varExp)) {
            return false;
        }
        if (this.sinMap.size() != another.sinMap.size()) {
            return false;
        } else if (!this.sinMap.isEmpty()) {
            for (HashMap.Entry<Poly, Integer> sinEntry : this.sinMap.entrySet()) {
                if (!another.sinMap.containsKey(sinEntry.getKey())) {
                    return false;
                } else if (!another.sinMap.get(sinEntry.getKey()).equals(sinEntry.getValue())) {
                    return false;
                }
            }
        }
        if (this.cosMap.size() != another.cosMap.size()) {
            return false;
        } else if (!this.cosMap.isEmpty()) {
            for (HashMap.Entry<Poly, Integer> cosEntry : this.cosMap.entrySet()) {
                if (!another.cosMap.containsKey(cosEntry.getKey())) {
                    return false;
                } else if (!another.cosMap.get(cosEntry.getKey()).equals(cosEntry.getValue())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void negate() {
        this.coe = this.coe.negate();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (this.coe.equals(BigInteger.ZERO)) {
            return "";
        } else {
            sb.append(this.coe);
        }
        sb.append("*");
        sb.append("x^").append(this.varExp);
        if (!this.sinMap.isEmpty()) {
            for (Poly sinKey : this.sinMap.keySet()) {
                sb.append("*");
                String inside = sinKey.toString();
                Integer pow = this.sinMap.get(sinKey);
                if (inside.equals("0") && pow != 0) {
                    return "";
                }
                if (pow == 0) {
                    sb.append(1);
                } else {
                    if (hasBracket(inside)) {
                        sb.append("sin((").append(inside).append("))^").append(pow);
                    } else {
                        sb.append("sin(").append(inside).append(")^").append(pow);
                    }
                }
            }
        }
        if (!this.cosMap.isEmpty()) {
            for (Poly cosKey : this.cosMap.keySet()) {
                sb.append("*");
                String inside = cosKey.toString();
                Integer pow = this.cosMap.get(cosKey);
                if (pow == 0) {
                    sb.append(1);
                } else {
                    if (inside.equals("0")) {
                        sb.append("1");
                    } else if (hasBracket(inside)) {
                        sb.append("cos((").append(inside).append("))^").append(pow);
                    } else {
                        sb.append("cos(").append(inside).append(")^").append(pow);
                    }
                }
            }
        }
        return simplify(sb.toString());
    }

    private boolean hasBracket(String s) {
        Pattern pattern = Pattern.compile("[+-//*]+");
        Matcher matcher = pattern.matcher(s);
        return matcher.find();
    }

    private String simplify(String string) {
        String string1 = string.replaceAll("x\\^0(?!\\d)", "1");
        String string2 = string1.replaceAll("\\^1(?!\\d)", "");
        string1 = string2.replaceAll("(?<!\\d)1\\*", "");
        return string1.replaceAll("\\*1(?!\\d)", "");
    }

}
