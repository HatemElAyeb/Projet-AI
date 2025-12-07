package code;

public class TestDeliveryPlanner {

    public static void main(String[] args) {

        // 4x4 grid
        // P = 2 customers
        // S = 2 stores
        // customers at (1,3) and (3,3)
        String initialState = "4;4;2;2;1,3,3,3;";

        // Free traffic everywhere with cost 1
        StringBuilder traffic = new StringBuilder();
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {
                if (x + 1 < 4) traffic.append(x).append(",").append(y).append(",")
                        .append(x + 1).append(",").append(y).append(",1;");
                if (x - 1 >= 0) traffic.append(x).append(",").append(y).append(",")
                        .append(x - 1).append(",").append(y).append(",1;");
                if (y + 1 < 4) traffic.append(x).append(",").append(y).append(",")
                        .append(x).append(",").append(y + 1).append(",1;");
                if (y - 1 >= 0) traffic.append(x).append(",").append(y).append(",")
                        .append(x).append(",").append(y - 1).append(",1;");
            }
        }

        String res = DeliveryPlanner.plan(
                initialState,
                traffic.toString(),
                "BF",
                true
        );

        System.out.println(res);
    }
}
