package bg.sofia.uni.fmi.mjt.eventbus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.eventbus.comparator.EventComparator;
import bg.sofia.uni.fmi.mjt.eventbus.events.Event;
import bg.sofia.uni.fmi.mjt.eventbus.exception.MissingSubscriptionException;
import bg.sofia.uni.fmi.mjt.eventbus.subscribers.Subscriber;

public class EventBusImpl implements EventBus {
    private final Map<Class<? extends Event<?>>, Set<Subscriber<?>>> eventsSubscribers;
    private final Map<Class<? extends Event<?>>, Set<Event<?>>> eventLogs;

    public EventBusImpl() {
        this.eventsSubscribers = new HashMap<>();
        this.eventLogs = new HashMap<>();
    }

    @Override
    public <T extends Event<?>> void subscribe(Class<T> eventType, Subscriber<? super T> subscriber) {
        validateEventTypeAndSubscriber(eventType, subscriber);
        if (!eventsSubscribers.containsKey(eventType)) {
            eventsSubscribers.put(eventType, new HashSet<>());
        }
        eventsSubscribers.get(eventType).add(subscriber);
    }

    @Override
    public <T extends Event<?>> void unsubscribe(Class<T> eventType, Subscriber<? super T> subscriber)
            throws MissingSubscriptionException {
        validateEventTypeAndSubscriber(eventType, subscriber);
        if (!eventsSubscribers.containsKey(eventType) ||
                !eventsSubscribers.get(eventType).contains(subscriber)) {
            throw new MissingSubscriptionException("Subscriber is not subscribed to the event type");
        }
        eventsSubscribers.get(eventType).remove(subscriber);
    }

    @Override
    public <T extends Event<?>> void publish(T event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        // This cast is safe because we know the event's actual runtime class
        Class<? extends Event<?>> eventType = (Class<? extends Event<?>>) event.getClass();

        if (!eventLogs.containsKey(eventType)) {
            eventLogs.put(eventType, new HashSet<>());
        }
        eventLogs.get(eventType).add(event);

        if (eventsSubscribers.containsKey(eventType)) {
            for (Subscriber<?> subscriber : eventsSubscribers.get(eventType)) {
                // This unchecked cast is safe because we only add subscribers of type
                // Subscriber<? super T> for a given event type T in the subscribe() method.
                Subscriber<T> typedSubscriber = (Subscriber<T>) subscriber;
                typedSubscriber.onEvent(event);
            }
        }
    }

    @Override
    public void clear() {
        eventsSubscribers.clear();
        eventLogs.clear();
    }

    @Override
    public Collection<? extends Event<?>> getEventLogs(Class<? extends Event<?>> eventType,
            Instant from, Instant to) {
        if (eventType == null || from == null || to == null) {
            throw new IllegalArgumentException("Event type, from, and to cannot be null");
        }

        if (!eventLogs.containsKey(eventType)) {
            return List.of();
        }

        List<Event<?>> filteredEvents = new ArrayList<>();
        for (Event<?> event : eventLogs.get(eventType)) {
            Instant timestamp = event.getTimestamp();
            if (!timestamp.isBefore(from) && timestamp.isBefore(to)) {
                filteredEvents.add(event);
            }
        }

        filteredEvents.sort(new EventComparator<>());
        return Collections.unmodifiableList(filteredEvents);
    }

    @Override
    public <T extends Event<?>> Collection<Subscriber<?>> getSubscribersForEvent(Class<T> eventType) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type cannot be null");
        }

        if (!eventsSubscribers.containsKey(eventType)) {
            return List.of();
        }

        return Collections.unmodifiableCollection(eventsSubscribers.get(eventType));
    }

    private void validateEventTypeAndSubscriber(Class<? extends Event<?>> eventType,
            Subscriber<?> subscriber) {
        if (eventType == null || subscriber == null) {
            throw new IllegalArgumentException("Event type cannot be null");
        }
    }
}
