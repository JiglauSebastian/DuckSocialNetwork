package domain;

import java.util.Objects;


public class Tuple<E1, E2> {
    private E1 left;
    private E2 right;

    public Tuple(E1 left, E2 right) { this.left = left; this.right = right; }
    public E1 getLeft() { return left; }
    public E2 getRight() { return right; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(left, ((Tuple<?, ?>) obj).left) &&
                Objects.equals(right, ((Tuple<?, ?>) obj).right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right);
    }
}