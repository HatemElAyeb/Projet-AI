package code;
import java.util.Objects;

public class DeliveryState {
    public final int x;  // column (0..m-1)
    public final int y;  // row (0..n-1)

    public DeliveryState(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Important so HashSet / HashMap work correctly
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeliveryState)) return false;
        DeliveryState other = (DeliveryState) o;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
