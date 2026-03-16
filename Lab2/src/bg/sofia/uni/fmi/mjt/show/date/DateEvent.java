package bg.sofia.uni.fmi.mjt.show.date;

public class DateEvent {
    private static final int TENSION_LEVEL_MIN = 0;
    private static final int TENSION_LEVEL_MAX = 10;

    private final String location;
    private final int tensionLevel;
    private final int duration;

    public DateEvent(String location, int tensionLevel, int duration) {
        this.location = location;
        this.duration = duration;
        int clamped = tensionLevel;
        if (clamped < TENSION_LEVEL_MIN) {
            clamped = TENSION_LEVEL_MIN;
        }
        if (clamped > TENSION_LEVEL_MAX) {
            clamped = TENSION_LEVEL_MAX;
        }
        this.tensionLevel = clamped;
    }

    public String getLocation() {
        return location;
    }

    public int getTensionLevel() {
        return tensionLevel;
    }

    public int getDuration() {
        return duration;
    }
}