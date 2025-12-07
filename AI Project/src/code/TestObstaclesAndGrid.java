package code;

public class TestObstaclesAndGrid {

    public static void main(String[] args) {

        // 5x5 grid
        // P = 2 customers
        // S = 1 store
        // customers at (4,0) and (4,4)
        String initialState = "5;5;2;1;4,0,4,4;";

        StringBuilder traffic = new StringBuilder();

        // First: full grid, traffic = 1 everywhere between neighbors
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {

                if (x + 1 < 5) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x + 1).append(",").append(y).append(",1;");
                }
                if (x - 1 >= 0) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x - 1).append(",").append(y).append(",1;");
                }
                if (y + 1 < 5) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y + 1).append(",1;");
                }
                if (y - 1 >= 0) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y - 1).append(",1;");
                }
            }
        }

        // Now: block some roads on the bottom row (y = 0)
        // Block (1,0) <-> (2,0) and (2,0) <-> (3,0)
        // by setting traffic to 0 for both directions

        // (1,0) -> (2,0) and back
        traffic.append("1,0,2,0,0;");
        traffic.append("2,0,1,0,0;");

        // (2,0) -> (3,0) and back
        traffic.append("2,0,3,0,0;");
        traffic.append("3,0,2,0,0;");

        String result = DeliveryPlanner.plan(
                initialState,
                traffic.toString(),
                "BF",   // use BFS for clarity
                true    // visualize = true
        );

        System.out.println("Planner result: " + result);
    }
}
