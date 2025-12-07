package code;

import java.util.*;
import java.util.function.Function;

public class GenericSearch {
    public static int lastNodesExpanded = 0;
    /* ----------- BFS ----------- */

    public static <S, A> Node<S, A> breadthFirstSearch(SearchProblem<S, A> problem) {
        lastNodesExpanded = 0;

        Node<S, A> root = new Node<>(problem.getInitialState(), null, null, 0);
        if (problem.isGoal(root.state)) return root;

        Deque<Node<S, A>> frontier = new ArrayDeque<>();
        Set<S> explored = new HashSet<>();

        frontier.addLast(root);
        explored.add(root.state);

        while (!frontier.isEmpty()) {
            Node<S, A> node = frontier.removeFirst();
            lastNodesExpanded++;

            for (Successor<S, A> succ : problem.getSuccessors(node.state)) {
                S s = succ.state;
                if (explored.contains(s)) continue;

                int cost = node.pathCost + problem.stepCost(node.state, succ.action, s);
                Node<S, A> child = new Node<>(s, node, succ.action, cost);

                if (problem.isGoal(s)) return child;

                frontier.addLast(child);
                explored.add(s);
            }
        }
        return null;
    }


    /* ----------- DFS ----------- */

    public static <S, A> Node<S, A> depthFirstSearch(SearchProblem<S, A> problem) {
        lastNodesExpanded = 0;

        Node<S, A> root = new Node<>(problem.getInitialState(), null, null, 0);
        if (problem.isGoal(root.state)) return root;

        Deque<Node<S, A>> frontier = new ArrayDeque<>();
        Set<S> explored = new HashSet<>();

        frontier.addLast(root);
        explored.add(root.state);

        while (!frontier.isEmpty()) {
            Node<S, A> node = frontier.removeLast(); // LIFO
            lastNodesExpanded++;

            for (Successor<S, A> succ : problem.getSuccessors(node.state)) {
                S s = succ.state;
                if (explored.contains(s)) continue;

                int cost = node.pathCost + problem.stepCost(node.state, succ.action, s);
                Node<S, A> child = new Node<>(s, node, succ.action, cost);

                if (problem.isGoal(s)) return child;

                frontier.addLast(child);
                explored.add(s);
            }
        }
        return null;
    }


    /* ----------- Uniform Cost Search ----------- */

    public static <S, A> Node<S, A> uniformCostSearch(SearchProblem<S, A> problem) {
        return bestFirstSearch(problem, n -> n.pathCost);
    }

    /* ----------- Greedy Search ----------- */

    public static <S, A> Node<S, A> greedySearch(
            SearchProblem<S, A> problem,
            Function<S, Integer> h) {

        return bestFirstSearch(problem, n -> h.apply(n.state));
    }

    /* ----------- A* Search ----------- */

    public static <S, A> Node<S, A> aStarSearch(
            SearchProblem<S, A> problem,
            Function<S, Integer> h) {

        return bestFirstSearch(problem, n -> n.pathCost + h.apply(n.state));
    }

    /* ----------- Shared best-first engine (UCS / Greedy / A*) ----------- */

    private static <S, A> Node<S, A> bestFirstSearch(
            SearchProblem<S, A> problem,
            ToIntFunctionNode<S, A> f) {

        lastNodesExpanded = 0;

        Node<S, A> root = new Node<>(problem.getInitialState(), null, null, 0);
        PriorityQueue<Node<S, A>> frontier =
                new PriorityQueue<>(Comparator.comparingInt(f::value));

        Map<S, Integer> best = new HashMap<>();

        frontier.add(root);
        best.put(root.state, f.value(root));

        while (!frontier.isEmpty()) {
            Node<S, A> node = frontier.poll();
            lastNodesExpanded++;

            if (problem.isGoal(node.state)) return node;

            for (Successor<S, A> succ : problem.getSuccessors(node.state)) {
                S s = succ.state;
                int step = problem.stepCost(node.state, succ.action, s);
                int newPathCost = node.pathCost + step;
                Node<S, A> child = new Node<>(s, node, succ.action, newPathCost);
                int fv = f.value(child);

                Integer oldBest = best.get(s);
                if (oldBest == null || fv < oldBest) {
                    best.put(s, fv);
                    frontier.add(child);
                }
            }
        }
        return null;
    }

    // ------------- Depth Limited Search (used by ID) -------------

    private static <S, A> Node<S, A> depthLimitedSearch(
            SearchProblem<S, A> problem,
            int limit,
            boolean[] cutOffFlag) {

        Node<S, A> root = new Node<>(problem.getInitialState(), null, null, 0);
        Deque<Node<S, A>> frontier = new ArrayDeque<>();
        Set<S> explored = new HashSet<>();

        frontier.addLast(root);
        explored.add(root.state);

        while (!frontier.isEmpty()) {
            Node<S, A> node = frontier.removeLast(); // stack (DFS)

            if (node.depth > limit) {
                cutOffFlag[0] = true;
                continue;
            }

            lastNodesExpanded++;

            if (problem.isGoal(node.state)) {
                return node;
            }

            for (Successor<S, A> succ : problem.getSuccessors(node.state)) {
                S s = succ.state;
                if (explored.contains(s)) continue;

                int step = problem.stepCost(node.state, succ.action, s);
                int newPathCost = node.pathCost + step;
                Node<S, A> child = new Node<>(s, node, succ.action, newPathCost);

                if (child.depth > limit) {
                    cutOffFlag[0] = true;
                    continue;
                }

                frontier.addLast(child);
                explored.add(s);
            }
        }
        return null; // no solution within this depth
    }
    // ------------- Iterative Deepening Search (ID) -------------

    public static <S, A> Node<S, A> iterativeDeepeningSearch(SearchProblem<S, A> problem) {

        lastNodesExpanded = 0;

        int limit = 0;
        while (true) {
            boolean[] cutOffFlag = new boolean[]{false};
            Node<S, A> result = depthLimitedSearch(problem, limit, cutOffFlag);

            if (result != null) {
                return result;  // found goal
            }

            if (!cutOffFlag[0]) {
                // no cutoff and no solution: nothing deeper to explore
                return null;
            }

            limit++;
            // safety guard, can be tuned or removed if you want
            if (limit > 1000) {
                return null;
            }
        }
    }

    /* small functional interface so we don't expose Node in java.util.function */
    private interface ToIntFunctionNode<S, A> {
        int value(Node<S, A> node);
    }

    /* ----------- Helper to extract the plan from a goal node ----------- */

    public static <S, A> List<A> extractActions(Node<S, A> goal) {
        List<A> actions = new ArrayList<>();
        Node<S, A> current = goal;
        while (current != null && current.action != null) {
            actions.add(current.action);
            current = current.parent;
        }
        Collections.reverse(actions);
        return actions;
    }
}
