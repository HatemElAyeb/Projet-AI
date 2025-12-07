package code;

public class TestDeliverySearch {

    public static void main(String[] args) {

        // Create search object
        DeliverySearch ds = new DeliverySearch();

        // ---------- Manually configure a 4x4 grid ----------
        ds.m = 4; // width (x)
        ds.n = 4; // height (y)

        // ---------- Add traffic for all allowed moves ----------
        // Format: (x1,y1) -> (x2,y2) = cost

        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {

                if (x + 1 < 4) ds.traffic.put(ds.edgeKey(x, y, x + 1, y), 1);
                if (x - 1 >= 0) ds.traffic.put(ds.edgeKey(x, y, x - 1, y), 1);
                if (y + 1 < 4) ds.traffic.put(ds.edgeKey(x, y, x, y + 1), 1);
                if (y - 1 >= 0) ds.traffic.put(ds.edgeKey(x, y, x, y - 1), 1);
            }
        }

        // ---------- Define start and goal ----------
        DeliveryState start = new DeliveryState(0, 0);
        DeliveryState goal  = new DeliveryState(3, 3);

        // ---------- Run BFS ----------
        System.out.println("=== BFS ===");
        String bfsResult = ds.path(start, goal, "BF");
        System.out.println(bfsResult);

        // ---------- Run DFS ----------
        System.out.println("\n=== DFS ===");
        String dfsResult = ds.path(start, goal, "DF");
        System.out.println(dfsResult);
    }
}
