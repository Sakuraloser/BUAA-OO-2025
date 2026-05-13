public class FloorExchange {

    public static String toString(int floor) {
        if (floor < 5) {
            return "B" + (5 - floor);
        } else {
            return "F" + (floor - 4);
        }
    }

    public static int toNumber(String floor) {
        if (floor.charAt(0) == 'B') {
            return 5 - Integer.parseInt(floor.substring(1));
        } else {
            return 4 + Integer.parseInt(floor.substring(1));
        }
    }
}
