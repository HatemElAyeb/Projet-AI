package code;

import java.util.*;

public class DeliverySearch extends GenericSearch
        implements SearchProblem<DeliveryState, String> {

    // Grid dimensions
    public int m; // width
    public int n; // height
    public int P;
    public int S;


    // Customers positions (from initialState string)
    public List<DeliveryState> customers = new ArrayList<>();

    // Tunnel description
    public static class Tunnel {
        public final int x1, y1, x2, y2;

        public Tunnel(int x1, int y1, int x2, int y2) {
            this.x1 = x1; this.y1 = y1;
            this.x2 = x2; this.y2 = y2;
        }
    }

    public List<Tunnel> tunnels = new ArrayList<>();

    // Traffic for each directed edge (srcX,srcY) -> (dstX,dstY)
    public Map<String, Integer> traffic = new HashMap<>();

    // For a single call to path(...), we will set:
    private DeliveryState start;
    private DeliveryState goal;

    // ------------- Public static entry point required by teacher -------------

    // You will likely have to adapt this signature later when you know exactly
    // how the test code calls solve / path, but keep this for now as a helper.
    public static String solve(String initialState, String trafficStr, String strategy, boolean visualize) {

        DeliverySearch ds = new DeliverySearch();

        ds.parseInitialState(initialState);
        ds.parseTraffic(trafficStr);

        StringBuilder fullPlan = new StringBuilder();
        int totalCost = 0;
        int totalExpanded = 0;

        // One truck, serving customers in given order (simplified version first)
        DeliveryState start = ds.customers.get(0); // will adapt later

        for (int i = 1; i < ds.customers.size(); i++) {

            DeliveryState goal = ds.customers.get(i);

            String result = ds.path(start, goal, strategy);

            String[] parts = result.split(";");
            String plan   = parts[0];
            int cost      = Integer.parseInt(parts[1]);
            int expanded  = Integer.parseInt(parts[2]);

            if (!plan.equals("no-plan")) {
                if (fullPlan.length() > 0) fullPlan.append(",");
                fullPlan.append(plan);
            }

            totalCost += cost;
            totalExpanded += expanded;

            start = goal;
        }

        return fullPlan + ";" + totalCost + ";" + totalExpanded;
    }


    // ------------- Parsing helpers (to be completed in the next step) -------------

    public void parseInitialState(String initialState) {

        String[] parts = initialState.split(";");

        // 1) Grid size m; n;
        this.m = Integer.parseInt(parts[0]);
        this.n = Integer.parseInt(parts[1]);

        // 2) Number of packages P
        this.P = Integer.parseInt(parts[2]);

        // 3) Number of stores S
        this.S = Integer.parseInt(parts[3]);

        // 4) Customers
        this.customers.clear();
        if (!parts[4].isEmpty()) {
            String[] coords = parts[4].split(",");
            for (int i = 0; i < coords.length; i += 2) {
                int x = Integer.parseInt(coords[i]);
                int y = Integer.parseInt(coords[i + 1]);
                customers.add(new DeliveryState(x, y));
            }
        }

        // 5) Tunnels
        this.tunnels.clear();
        if (parts.length > 5 && !parts[5].isEmpty()) {
            String[] tunnelParts = parts[5].split(",");
            for (int i = 0; i < tunnelParts.length; i += 4) {
                int x1 = Integer.parseInt(tunnelParts[i]);
                int y1 = Integer.parseInt(tunnelParts[i + 1]);
                int x2 = Integer.parseInt(tunnelParts[i + 2]);
                int y2 = Integer.parseInt(tunnelParts[i + 3]);
                tunnels.add(new Tunnel(x1, y1, x2, y2));
            }
        }
    }




    public void parseTraffic(String trafficStr) {

        traffic.clear();

        if (trafficStr == null || trafficStr.isEmpty()) return;

        String[] parts = trafficStr.split(";");

        for (String p : parts) {
            String[] vals = p.split(",");
            int x1 = Integer.parseInt(vals[0]);
            int y1 = Integer.parseInt(vals[1]);
            int x2 = Integer.parseInt(vals[2]);
            int y2 = Integer.parseInt(vals[3]);
            int t  = Integer.parseInt(vals[4]);

            traffic.put(edgeKey(x1, y1, x2, y2), t);
        }
    }


    public String edgeKey(int x1, int y1, int x2, int y2) {
        return x1 + "," + y1 + "," + x2 + "," + y2;
    }

    // ------------- SearchProblem interface implementation -------------

    @Override
    public DeliveryState getInitialState() {
        return start;
    }

    @Override
    public boolean isGoal(DeliveryState state) {
        return state.equals(goal);
    }

    @Override
    public List<Successor<DeliveryState, String>> getSuccessors(DeliveryState state) {
        List<Successor<DeliveryState, String>> result = new ArrayList<>();

        int x = state.x;
        int y = state.y;

        // Up
        addMove(result, state, "up", x, y + 1);

        // Down
        addMove(result, state, "down", x, y - 1);

        // Left
        addMove(result, state, "left", x - 1, y);

        // Right
        addMove(result, state, "right", x + 1, y);

        // Tunnel
        addTunnelMoves(result, state);

        return result;
    }

    @Override
    public int stepCost(DeliveryState fromState, String action, DeliveryState toState) {
        // Tunnel cost = Manhattan distance between entrances
        if ("tunnel".equals(action)) {
            return Math.abs(fromState.x - toState.x) + Math.abs(fromState.y - toState.y);
        }

        // Road segments use the traffic table
        Integer t = traffic.get(edgeKey(fromState.x, fromState.y, toState.x, toState.y));
        if (t == null || t == 0) {
            return Integer.MAX_VALUE / 4; // effectively impossible
        }
        return t;
    }


    // ------------- Internal helpers -------------

    private void addMove(List<Successor<DeliveryState, String>> result,
                         DeliveryState from, String action, int nx, int ny) {
        // Check inside grid
        if (nx < 0 || nx >= m || ny < 0 || ny >= n) return;

        // Check traffic: if 0 or missing, do not add
        Integer t = traffic.get(edgeKey(from.x, from.y, nx, ny));
        if (t == null || t == 0) return;

        DeliveryState next = new DeliveryState(nx, ny);
        result.add(new Successor<>(next, action));
    }

    private void addTunnelMoves(List<Successor<DeliveryState, String>> result,
                                DeliveryState from) {
        for (Tunnel tunnel : tunnels) {
            if (from.x == tunnel.x1 && from.y == tunnel.y1) {
                DeliveryState otherEnd = new DeliveryState(tunnel.x2, tunnel.y2);
                result.add(new Successor<>(otherEnd, "tunnel"));
            } else if (from.x == tunnel.x2 && from.y == tunnel.y2) {
                DeliveryState otherEnd = new DeliveryState(tunnel.x1, tunnel.y1);
                result.add(new Successor<>(otherEnd, "tunnel"));
            }
        }
    }

    // ------------- Convenience method to run search for one trip -------------

    public String path(DeliveryState start, DeliveryState goal, String strategy) {
        this.start = start;
        this.goal = goal;

        Node<DeliveryState, String> goalNode;

        switch (strategy) {
            case "BF":
                goalNode = GenericSearch.breadthFirstSearch(this);
                break;
            case "DF":
                goalNode = GenericSearch.depthFirstSearch(this);
                break;
            case "UC":
                goalNode = GenericSearch.uniformCostSearch(this);
                break;
            case "GR1":
                goalNode = GenericSearch.greedySearch(this, this::heuristic1);
                break;
            case "GR2":
                goalNode = GenericSearch.greedySearch(this, this::heuristic2);
                break;
            case "AS1":
                goalNode = GenericSearch.aStarSearch(this, this::heuristic1);
                break;
            case "AS2":
                goalNode = GenericSearch.aStarSearch(this, this::heuristic2);
                break;
            case "ID":
                goalNode = GenericSearch.iterativeDeepeningSearch(this);
                break;
            default:
                throw new IllegalArgumentException("Unknown strategy: " + strategy);
        }

        int nodesExpanded = GenericSearch.lastNodesExpanded;

        if (goalNode == null) {
            return "no-plan;0;" + nodesExpanded;
        }

        // Build plan string from actions
        java.util.List<String> actions = GenericSearch.extractActions(goalNode);
        String plan = String.join(",", actions);

        int cost = goalNode.pathCost;

        return plan + ";" + cost + ";" + nodesExpanded;
    }

    // Heuristic 1: Manhattan distance to goal
    private int heuristic1(DeliveryState s) {
        if (goal == null) return 0;
        return Math.abs(s.x - goal.x) + Math.abs(s.y - goal.y);
    }

    // Heuristic 2: Euclidean distance (floored)
    private int heuristic2(DeliveryState s) {
        if (goal == null) return 0;
        int dx = s.x - goal.x;
        int dy = s.y - goal.y;
        return (int) Math.floor(Math.sqrt(dx * dx + dy * dy));
    }
    public char[][] GenGrid(List<DeliveryState> stores) {
        char[][] grid = new char[m][n];

        // empty
        for (int x = 0; x < m; x++) {
            for (int y = 0; y < n; y++) {
                grid[x][y] = '.';
            }
        }

        // tunnels
        for (Tunnel t : tunnels) {
            grid[t.x1][t.y1] = 'T';
            grid[t.x2][t.y2] = 'T';
        }

        // stores
        for (int i = 0; i < stores.size(); i++) {
            DeliveryState s = stores.get(i);
            grid[s.x][s.y] = (char) ('S' + i);
        }

        // customers
        for (int i = 0; i < customers.size(); i++) {
            DeliveryState c = customers.get(i);
            grid[c.x][c.y] = (char) ('0' + i);
        }

        return grid;
    }



}
