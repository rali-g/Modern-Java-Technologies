package bg.sofia.uni.fmi.mjt.show.ergenka;

import bg.sofia.uni.fmi.mjt.show.date.DateEvent;

public class HumorousErgenka implements Ergenka {
    private final String name;
    private final short age;
    private final int romanceLevel;
    private final int humorLevel;
    private int rating;

    public HumorousErgenka(String name, short age, int romanceLevel, int humorLevel, int rating) {
        this.name = name;
        this.age = age;
        this.romanceLevel = romanceLevel;
        this.humorLevel = humorLevel;
        this.rating = rating;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public short getAge() {
        return age;
    }

    @Override
    public int getRomanceLevel() {
        return romanceLevel;
    }

    @Override
    public int getHumorLevel() {
        return humorLevel;
    }

    @Override
    public int getRating() {
        return rating;
    }

    @Override
    public void reactToDate(DateEvent dateEvent) {
        if (dateEvent == null) {
            return;
        }
        int tension = dateEvent.getTensionLevel();
        if (tension <= 0) {
            tension = 1;
        }
        int delta = humorLevel * 5 / tension
                + Math.floorDiv(romanceLevel, 3) + calculateBonuses(dateEvent);
        rating += delta;
    }

    private int calculateBonuses(DateEvent dateEvent) {
        int duration = dateEvent.getDuration();
        if (duration < 30) {
            return -2;
        }
        if (duration <= 90) {
            return 4;
        }
        if (duration <= 120) {
            return 0;
        }
        return -3;
    }
}