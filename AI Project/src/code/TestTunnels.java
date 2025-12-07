package code;

public class TestTunnels {

    public static void main(String[] args) {

        // Grid 5x3
        // P = 1 customer
        // S = 1 store
        // Customer D1 at (4,0)
        // Tunnel between (1,0) and (3,0)
        //
        // initialState format: m;n;P;S;customers;tunnels
        String initialState = "6;3;1;1;5,0;1,0,3,0";

        StringBuilder traffic = new StringBuilder();

        // base traffic: cost 1 for all neighbor edges
        for (int x = 0; x < 6; x++) {
            for (int y = 0; y < 3; y++) {

                if (x + 1 < 6) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x + 1).append(",").append(y).append(",1;");
                }
                if (x - 1 >= 0) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x - 1).append(",").append(y).append(",1;");
                }
                if (y + 1 < 3) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y + 1).append(",1;");
                }
                if (y - 1 >= 0) {
                    traffic.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y - 1).append(",1;");
                }
            }
        }

        // make the normal road between (1,0)-(2,0)-(3,0) very expensive
        // so the tunnel is cheaper

        // (1,0) <-> (2,0)
        traffic.append("1,0,2,0,10;");
        traffic.append("2,0,1,0,10;");

        // (2,0) <-> (3,0)
        traffic.append("2,0,3,0,10;");
        traffic.append("3,0,2,0,10;");

        // Now run planner with Uniform Cost Search so costs matter
        String result = DeliveryPlanner.plan(
                initialState,
                traffic.toString(),
                "UC",   // UC to see cost minimization
                true    // visualize
        );

        System.out.println("Planner result: " + result);
    }
}
