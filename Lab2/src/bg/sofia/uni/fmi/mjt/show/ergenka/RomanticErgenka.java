package bg.sofia.uni.fmi.mjt.show.ergenka;

import bg.sofia.uni.fmi.mjt.show.date.DateEvent;

public class RomanticErgenka implements Ergenka {
    private final String name;
    private final short age;
    private final int romanceLevel;
    private final int humorLevel;
    private final String favoriteDateLocation;
    private int rating;

    public RomanticErgenka(String name, short age, int romanceLevel, int humorLevel, int rating, String favoriteDateLocation) {
        this.name = name;
        this.age = age;
        this.romanceLevel = romanceLevel;
        this.humorLevel = humorLevel;
        this.rating = rating;
        this.favoriteDateLocation = favoriteDateLocation;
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
        int delta = romanceLevel * 7 / tension
                + Math.floorDiv(humorLevel, 3) + calculateBonuses(dateEvent);
        rating += delta;
    }

    private int calculateBonuses(DateEvent dateEvent) {
        if (dateEvent == null) {
            return 0;
        }
        int bonuses = 0;
        if (favoriteDateLocation != null && favoriteDateLocation.equalsIgnoreCase(dateEvent.getLocation())) {
            bonuses += 5;
        }
        int duration = dateEvent.getDuration();
        if (duration < 30) {
            bonuses -= 3;
        } else if (duration > 120) {
            bonuses -= 2;
        }
        return bonuses;
    }
}