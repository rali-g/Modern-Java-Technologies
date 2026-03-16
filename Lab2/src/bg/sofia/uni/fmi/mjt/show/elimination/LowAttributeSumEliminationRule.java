package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class LowAttributeSumEliminationRule implements EliminationRule {
    private final int threshold;

    public LowAttributeSumEliminationRule(int threshold) {
        this.threshold = threshold;
    }

    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {
        if (ergenkas == null) {
            return new Ergenka[0];
        }
        Ergenka[] newErgenkas = new Ergenka[ergenkas.length - getAmountOfErgenkasWithLessThreshold(ergenkas)];
        int index = 0;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && (ergenka.getHumorLevel() + ergenka.getRomanceLevel() >= threshold)) {
                newErgenkas[index++] = ergenka;
            }
        }
        return newErgenkas;
    }

    private int getAmountOfErgenkasWithLessThreshold(Ergenka[] ergenkas) {
        int amountOfErgenkasWithLessThreshold = 0;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && (ergenka.getHumorLevel() + ergenka.getRomanceLevel() < threshold)) {
                amountOfErgenkasWithLessThreshold++;
            }
        }
        return amountOfErgenkasWithLessThreshold;
    }
}