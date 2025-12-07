package code;

import java.util.List;

public interface SearchProblem<S, A> {
    S getInitialState();
    boolean isGoal(S state);
    List<Successor<S, A>> getSuccessors(S state);
    int stepCost(S fromState, A action, S toState);
}
