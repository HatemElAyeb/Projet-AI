package code;

public class TestDeliveryParsing {

    public static void main(String[] args) {

        DeliverySearch ds = new DeliverySearch();

        // 4x4 grid
        // 1 package, 1 store (dummy)
        // Customers at (0,0) and (3,3)
        String initialState = "4;4;1;1;0,0,1,3;";
        ds.parseInitialState(initialState);

        // Full free grid with cost = 1 everywhere
        StringBuilder trafficStr = new StringBuilder();
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {

                if (x + 1 < 4)
                    trafficStr.append(x).append(",").append(y).append(",")
                            .append(x + 1).append(",").append(y).append(",1;");

                if (x - 1 >= 0)
                    trafficStr.append(x).append(",").append(y).append(",")
                            .append(x - 1).append(",").append(y).append(",1;");

                if (y + 1 < 4)
                    trafficStr.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y + 1).append(",1;");

                if (y - 1 >= 0)
                    trafficStr.append(x).append(",").append(y).append(",")
                            .append(x).append(",").append(y - 1).append(",1;");
            }
        }

        ds.parseTraffic(trafficStr.toString());

        DeliveryState start = ds.customers.get(0); // (0,0)
        DeliveryState goal  = ds.customers.get(1); // (3,3)

        run(ds, start, goal, "BF");
        run(ds, start, goal, "DF");
        run(ds, start, goal, "UC");
        run(ds, start, goal, "GR1");
        run(ds, start, goal, "GR2");
        run(ds, start, goal, "AS1");
        run(ds, start, goal, "AS2");
        run(ds, start, goal, "ID"); // new
    }

    private static void run(DeliverySearch ds, DeliveryState start, DeliveryState goal, String strategy) {
        String result = ds.path(start, goal, strategy);
        System.out.println(strategy + " -> " + result);
    }
}
