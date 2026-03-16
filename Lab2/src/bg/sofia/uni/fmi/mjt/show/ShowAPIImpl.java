package bg.sofia.uni.fmi.mjt.show;

import bg.sofia.uni.fmi.mjt.show.date.DateEvent;
import bg.sofia.uni.fmi.mjt.show.elimination.EliminationRule;
import bg.sofia.uni.fmi.mjt.show.elimination.LowestRatingEliminationRule;
import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class ShowAPIImpl implements ShowAPI {
    private final EliminationRule[] defaultEliminationRules;
    private Ergenka[] ergenkas;

    public ShowAPIImpl(Ergenka[] ergenkas, EliminationRule[] defaultEliminationRules) {
        this.ergenkas = ergenkas;
        this.defaultEliminationRules = defaultEliminationRules;
    }

    @Override
    public Ergenka[] getErgenkas() {
        return ergenkas;
    }

    @Override
    public void playRound(DateEvent dateEvent) {
        if (ergenkas == null) {
            return;
        }
        if (dateEvent == null) {
            dateEvent = new DateEvent("Default", 0, 0);
        }
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null) {
                organizeDate(ergenka, dateEvent);
            }
        }
    }

    @Override
    public void eliminateErgenkas(EliminationRule[] eliminationRules) {
        if (eliminationRules == null || eliminationRules.length == 0) {
            if (defaultEliminationRules == null || defaultEliminationRules.length == 0) {
                applyRules(new EliminationRule[] { new LowestRatingEliminationRule() });
            } else {
                applyRules(defaultEliminationRules);
            }
            return;
        }
        applyRules(eliminationRules);
    }

    @Override
    public void organizeDate(Ergenka ergenka, DateEvent dateEvent) {
        if (ergenka == null) {
            return;
        }
        ergenka.reactToDate(dateEvent);
    }

    private void applyRules(EliminationRule[] eliminationRules) {
        if (eliminationRules == null) {
            return;
        }
        for (EliminationRule eliminationRule : eliminationRules) {
            if (eliminationRule != null) {
                ergenkas = eliminationRule.eliminateErgenkas(ergenkas);
                if (ergenkas == null) {
                    ergenkas = new Ergenka[0];
                }
            }
        }
    }
}