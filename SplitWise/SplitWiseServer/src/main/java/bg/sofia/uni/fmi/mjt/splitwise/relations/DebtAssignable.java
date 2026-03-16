package bg.sofia.uni.fmi.mjt.splitwise.relations;

import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationStateException;

/**
 * An interface representing entities that can have debts added between users.
 */
public interface DebtAssignable {

    /**
     * Adds a debt from the debtor to the creditor with the specified amount.
     *
     * @param debtor   the user who owes the debt
     * @param creditor the user who is owed the debt
     * @param amount   the amount of the debt
     * @throws IllegalArgumentException      if debtor or creditor is null, or if amount is not positive
     * @throws InvalidRelationStateException if the debtor and creditor are the same user or
     *                                       if the debtor or creditor are not related
     */
    void addDebt(User debtor, User creditor, double amount);

    /**
     * Retrieves the amount of debt between the debtor and creditor.
     *
     * @param debtor   the user who owes the debt
     * @param creditor the user who is owed the debt
     * @return the amount of debt, positive if the debtor owes the creditor,
     * negative if the creditor owes the debtor, or zero if there is no debt
     * @throws IllegalArgumentException      if debtor or creditor is null
     * @throws InvalidRelationStateException if the debtor and creditor are the same user or
     *                                       if the debtor or creditor are not related
     */
    double getDebt(User debtor, User creditor);
}
