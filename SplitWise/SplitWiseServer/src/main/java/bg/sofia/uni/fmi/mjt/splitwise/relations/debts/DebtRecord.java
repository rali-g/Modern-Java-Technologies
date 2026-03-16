package bg.sofia.uni.fmi.mjt.splitwise.relations.debts;

import java.util.HashMap;
import java.util.Map;

import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

/**
 * The DebtRecord class manages the debts between users. The class provides
 * methods to retrieve and update debts, ensuring that the data remains consistent and accurate.
 * It also includes validation to ensure that the inputs are valid and that the debt amounts are positive.
 */
public class DebtRecord {
    private static final double DEBT_THRESHOLD = 0.00001;
    private static final String DEBTOR = "Debtor";
    private static final String CREDITOR = "Creditor";
    private static final String AMOUNT = "Amount";
    private static final double ZERO = 0.0;

    /**
     * A mapping of debts between users, where the key is a pair of users (debtor and creditor).
     * The value represents the amount owed by the first user to the second user.
     */
    private final Map<Pair<User, User>, Double> debts;

    public DebtRecord() {
        this.debts = new HashMap<>();
    }

    /**
     * Retrieves the amount of debt between two users.
     *
     * @param debtor   The user who owes money.
     * @param creditor The user who is owed money.
     * @return The amount of debt, positive if the debtor owes the creditor,
     * negative if the creditor owes the debtor, or zero if there is no debt.
     * @throws IllegalArgumentException if either debtor or creditor is null.
     */
    public Double getDebt(User debtor, User creditor) {
        ValidationUtility.requireNonNull(debtor, DEBTOR);
        ValidationUtility.requireNonNull(creditor, CREDITOR);

        synchronized (this) {
            Pair<User, User> key1 = new Pair<>(debtor, creditor);
            Pair<User, User> key2 = new Pair<>(creditor, debtor);
            if (debts.containsKey(key1)) {
                return debts.get(key1);
            } else if (debts.containsKey(key2)) {
                return -debts.get(key2);
            } else {
                return ZERO;
            }
        }
    }

    /**
     * Adds a debt between two users. If there is already a debt in either direction,
     * it updates the amount accordingly.
     *
     * @param debtor   The user who owes money.
     * @param creditor The user who is owed money.
     * @param amount   The amount of debt to add, must be positive.
     * @throws IllegalArgumentException if either debtor or creditor is null
     *                                  or if the amount is not positive.
     */
    public void addDebt(User debtor, User creditor, double amount) {
        ValidationUtility.requireNonNull(debtor, DEBTOR);
        ValidationUtility.requireNonNull(creditor, CREDITOR);
        ValidationUtility.requirePositive(amount, AMOUNT);

        synchronized (this) {
            Pair<User, User> key1 = new Pair<>(debtor, creditor);
            Pair<User, User> key2 = new Pair<>(creditor, debtor);
            if (debts.containsKey(key1)) {
                debts.put(key1, debts.get(key1) + amount);
            } else if (debts.containsKey(key2)) {
                debts.put(key2, debts.get(key2) - amount);
            } else {
                debts.put(key1, amount);
            }

            clearIfNoDebt(key1, key2);
        }
    }

    private void clearIfNoDebt(Pair<User, User> key1, Pair<User, User> key2) {
        if (debts.containsKey(key1) && Math.abs(debts.get(key1)) < DEBT_THRESHOLD) {
            debts.remove(key1);
        }
        if (debts.containsKey(key2) && Math.abs(debts.get(key2)) < DEBT_THRESHOLD) {
            debts.remove(key2);
        }
    }
}
