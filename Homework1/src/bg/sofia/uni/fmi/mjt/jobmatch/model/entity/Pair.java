package bg.sofia.uni.fmi.mjt.jobmatch.model.entity;

public record Pair<S extends Comparable<S>, V extends Number>(S first, V second)
        implements Comparable<Pair<S, V>> {
    @Override
    public int compareTo(Pair<S, V> o) {
        int result = Double.compare(o.second.doubleValue(), this.second.doubleValue());
        if (result == 0) {
            return this.first.compareTo(o.first);
        }
        return result;
    }
}
