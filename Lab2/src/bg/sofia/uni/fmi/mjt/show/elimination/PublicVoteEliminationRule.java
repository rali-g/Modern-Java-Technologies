package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class PublicVoteEliminationRule implements EliminationRule {
    private final String[] votes;

    public PublicVoteEliminationRule(String[] votes) {
        this.votes = votes;
    }

    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {
        if (ergenkas == null || ergenkas.length == 0) {
            return new Ergenka[0];
        }
        String majority = findMajority();
        if (majority == null || !consistElement(ergenkas, majority)) {
            return ergenkas;
        }
        Ergenka[] newErgenkas = new Ergenka[ergenkas.length - 1];
        int index = 0;
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && !ergenka.getName().equals(majority)) {
                newErgenkas[index++] = ergenka;
            }
        }
        return newErgenkas;
    }

    private String findMajority() {
        if (votes == null) {
            return null;
        }
        int count = 0;
        String candidate = null;

        for (String vote : votes) {
            if (count == 0) {
                candidate = vote;
                count = 1;
            } else {
                if (vote != null && vote.equals(candidate)) {
                    count++;
                } else {
                    count--;
                }
            }
        }
        count = 0;
        for (String vote : votes) {
            if (vote != null && vote.equals(candidate))
                count++;
        }
        if (count > (votes.length / 2)) {
            return candidate;
        }
        return null;
    }

    private boolean consistElement(Ergenka[] ergenkas, String element) {
        for (Ergenka ergenka : ergenkas) {
            if (ergenka != null && ergenka.getName().equals(element)) {
                return true;
            }
        }
        return false;
    }
}