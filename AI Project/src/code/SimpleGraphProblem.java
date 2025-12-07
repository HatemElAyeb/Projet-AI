package code;

import java.util.*;

/**
 * Tiny test problem where BFS and DFS produce different solutions.
 *
 * Graph:
 * 1 -> 2, 3
 * 2 -> 6        (short path: 1-2-6)
 * 3 -> 4
 * 4 -> 6        (longer path: 1-3-4-6)
 * 6 -> (goal)
 */
public class SimpleGraphProblem implements SearchProblem<Integer, Integer> {

    private final Map<Integer, List<Integer>> graph = Map.of(
            1, List.of(2, 3),
            2, List.of(6),
            3, List.of(4),
            4, List.of(6),
            6, List.of()
    );

    private final int start = 1;
    private final int goal  = 6;

    @Override
    public Integer getInitialState() {
        return start;
    }

    @Override
    public boolean isGoal(Integer state) {
        return state == goal;
    }

    @Override
    public List<Successor<Integer, Integer>> getSuccessors(Integer state) {
        List<Successor<Integer, Integer>> result = new ArrayList<>();
        for (Integer next : graph.getOrDefault(state, List.of())) {
            // action = next state (just for testing)
            result.add(new Successor<>(next, next));
        }
        return result;
    }

    @Override
    public int stepCost(Integer fromState, Integer action, Integer toState) {
        return 1; // every edge costs 1
    }
}
