package bg.sofia.uni.fmi.mjt.eventbus.comparator;

import java.util.Comparator;

import bg.sofia.uni.fmi.mjt.eventbus.events.Event;

public class EventComparator<T extends Event<?>> implements Comparator<T> {
    @Override
    public int compare(T o1, T o2) {
        int result = Integer.compare(o1.getPriority(), o2.getPriority());
        if (result == 0) {
            result = o1.getTimestamp().compareTo(o2.getTimestamp());
        }
        return result;
    }
}
