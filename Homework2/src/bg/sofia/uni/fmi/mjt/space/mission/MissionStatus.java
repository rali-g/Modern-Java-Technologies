package bg.sofia.uni.fmi.mjt.space.mission;

public enum MissionStatus {
    SUCCESS("Success"),
    FAILURE("Failure"),
    PARTIAL_FAILURE("Partial Failure"),
    PRELAUNCH_FAILURE("Prelaunch Failure");

    private final String value;

    MissionStatus(String value) {
        this.value = value;
    }

    public static MissionStatus fromString(String status) {
        for (MissionStatus missionStatus : MissionStatus.values()) {
            if (missionStatus.value.equalsIgnoreCase(status)) {
                return missionStatus;
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + status);
    }

    public String toString() {
        return value;
    }
}