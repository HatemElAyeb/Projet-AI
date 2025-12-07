package code;

public class Node<S, A> {
    public final S state;
    public final Node<S, A> parent;
    public final A action;
    public final int pathCost;
    public final int depth;

    public Node(S state, Node<S, A> parent, A action, int pathCost) {
        this.state = state;
        this.parent = parent;
        this.action = action;
        this.pathCost = pathCost;
        this.depth = (parent == null) ? 0 : parent.depth + 1;
    }
}
