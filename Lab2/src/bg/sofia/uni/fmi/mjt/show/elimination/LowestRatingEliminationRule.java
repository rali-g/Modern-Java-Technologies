package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class LowestRatingEliminationRule implements EliminationRule {
    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {
        if (ergenkas == null) {
            return new Ergenka[0];
        }
        int minimumRating = getMinimumRating(ergenkas);
        int amountToRemove = getAmountOfErgenkasWithRatingOrNull(ergenkas, minimumRating);
        Ergenka[] newErgenkas = new Ergenka[ergenkas.length - amountToRemove];
        int index = 0;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && ergenka.getRating() > minimumRating) {
                newErgenkas[index++] = ergenka;
            }
        }
        return newErgenkas;
    }

    private int getMinimumRating(Ergenka[] ergenkas) {
        int minimumRating = Integer.MAX_VALUE;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && ergenka.getRating() < minimumRating) {
                minimumRating = ergenka.getRating();
            }
        }
        return minimumRating;
    }

    private int getAmountOfErgenkasWithRatingOrNull(Ergenka[] ergenkas, int rating) {
        int amount = 0;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka == null || ergenka.getRating() == rating) {
                amount++;
            }
        }
        return amount;
    }
}