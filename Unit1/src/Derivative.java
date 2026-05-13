public class Derivative implements Factor {

    private Factor origin;

    public Derivative(Factor origin) {
        this.origin = origin;
    }

    public Poly toPoly() {
        return origin.toPoly().differentiatePoly();
    }
}
