package code;

public class Successor<S, A> {
    public final S state;
    public final A action;

    public Successor(S state, A action) {
        this.state = state;
        this.action = action;
    }
}
