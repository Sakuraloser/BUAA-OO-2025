public class Power implements Factor {

    private Factor factor;
    private Integer pow;

    public Power(Factor factor) {
        this.factor = factor;
        this.pow = 1;
    }

    public Integer getPow() {
        return pow;
    }

    public Factor getFactor() {
        return factor;
    }

    public void setPow(int pow) {
        this.pow = pow;
    }

    public boolean factorEquals(Power other) {
        return this.factor.toPoly().equals(other.factor.toPoly());
    }

    public Poly toPoly() {
        Poly poly = factor.toPoly();
        return poly.powPoly(pow);
    }

}
