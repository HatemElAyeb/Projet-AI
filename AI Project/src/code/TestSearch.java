package code;

import java.util.List;

public class TestSearch {
    public static void main(String[] args) {
        SimpleGraphProblem problem = new SimpleGraphProblem();

        System.out.println("=== BFS ===");
        Node<Integer, Integer> bfsGoal = GenericSearch.breadthFirstSearch(problem);
        printResult(bfsGoal);

        System.out.println("\n=== DFS ===");
        Node<Integer, Integer> dfsGoal = GenericSearch.depthFirstSearch(problem);
        printResult(dfsGoal);
    }

    private static void printResult(Node<Integer, Integer> goal) {
        if (goal == null) {
            System.out.println("No solution found");
            return;
        }
        System.out.println("Goal state: " + goal.state);
        System.out.println("Path cost: " + goal.pathCost);

        List<Integer> actions = GenericSearch.extractActions(goal);
        System.out.println("Actions (visited states): " + actions);
    }
}
