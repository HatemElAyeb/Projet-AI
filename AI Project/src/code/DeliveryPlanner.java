package code;

import java.util.ArrayList;
import java.util.List;

public class DeliveryPlanner {

    // Main API requested in the spec
    public static String plan(String initialState,
                              String traffic,
                              String strategy,
                              boolean visualize) {

        // One DeliverySearch instance holding grid, traffic, tunnels
        DeliverySearch ds = new DeliverySearch();
        ds.parseInitialState(initialState);
        ds.parseTraffic(traffic);

        int P = ds.P; // number of packages / customers
        int S = ds.S; // number of stores / trucks

        List<DeliveryState> customers = new ArrayList<>(ds.customers);
        List<DeliveryState> stores = makeStores(ds.m, ds.n, S);

        StringBuilder result = new StringBuilder();

        // For each customer, choose cheapest store for that delivery
        for (int i = 0; i < P; i++) {

            DeliveryState customer = customers.get(i);

            int bestStoreIndex = -1;
            int bestCost = Integer.MAX_VALUE;
            String bestTripOutput = "no-plan;0;0";

            for (int s = 0; s < S; s++) {
                DeliveryState store = stores.get(s);

                String trip = ds.path(store, customer, strategy);
                String[] parts = trip.split(";");

                String planStr = parts[0];
                int cost = Integer.parseInt(parts[1]);

                if (planStr.equals("no-plan")) {
                    continue;
                }

                if (cost < bestCost) {
                    bestCost = cost;
                    bestStoreIndex = s;
                    bestTripOutput = trip;
                }
            }

            if (result.length() > 0) {
                result.append("|");
            }

            if (bestStoreIndex == -1) {
                // No store can reach this customer
                result.append("S").append(1)
                        .append("-D").append(i + 1)
                        .append(":no-plan;0;0");
            } else {
                DeliveryState bestStore = stores.get(bestStoreIndex);

                // Format: S1-D3:(plan;cost;nodesExpanded)
                result.append("S").append(bestStoreIndex + 1)
                        .append("-D").append(i + 1)
                        .append(":")
                        .append(bestTripOutput);

                if (visualize) {
                    visualizeTrip(ds, bestStore, customer, bestTripOutput, stores);

                }
            }
        }

        return result.toString();
    }

    // Very simple store placement heuristic
    // You can adjust this later once you know how stores are specified in tests
    private static List<DeliveryState> makeStores(int m, int n, int S) {
        List<DeliveryState> stores = new ArrayList<>();

        if (S >= 1) {
            stores.add(new DeliveryState(0, 0));          // bottom-left
        }
        if (S >= 2) {
            stores.add(new DeliveryState(m - 1, 0));      // bottom-right
        }
        if (S >= 3) {
            stores.add(new DeliveryState(0, n - 1));      // top-left
        }
        return stores;
    }

    private static void visualizeTrip(DeliverySearch ds,
                                      DeliveryState store,
                                      DeliveryState customer,
                                      String tripOutput,
                                      List<DeliveryState> stores) {

        char[][] grid = ds.GenGrid(stores);

        String plan = tripOutput.split(";")[0];
        String[] moves = plan.split(",");

        int x = store.x;
        int y = store.y;

        grid[x][y] = 'X'; // start

        for (String move : moves) {
            switch (move) {
                case "up":    y++; break;
                case "down":  y--; break;
                case "left":  x--; break;
                case "right": x++; break;
                case "tunnel":
                    // jump to other tunnel end
                    for (DeliverySearch.Tunnel t : ds.tunnels) {
                        if (x == t.x1 && y == t.y1) {
                            x = t.x2;
                            y = t.y2;
                            break;
                        } else if (x == t.x2 && y == t.y2) {
                            x = t.x1;
                            y = t.y1;
                            break;
                        }
                    }
                    break;
            }
            grid[x][y] = '*';
        }

        grid[customer.x][customer.y] = 'D';

        // print from top row down so (0,0) is bottom left visually
        for (int j = ds.n - 1; j >= 0; j--) {
            for (int i = 0; i < ds.m; i++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println();
    }


}
