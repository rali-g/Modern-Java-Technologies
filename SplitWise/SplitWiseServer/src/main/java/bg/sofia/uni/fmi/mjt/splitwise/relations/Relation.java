package bg.sofia.uni.fmi.mjt.splitwise.relations;

import java.util.Set;

import bg.sofia.uni.fmi.mjt.splitwise.exception.InvalidRelationStateException;
import bg.sofia.uni.fmi.mjt.splitwise.relations.debts.DebtRecord;
import bg.sofia.uni.fmi.mjt.splitwise.user.User;
import bg.sofia.uni.fmi.mjt.splitwise.utility.ValidationUtility;

public abstract sealed class Relation implements DebtAssignable permits Group, Friendship {
    private static final String AMOUNT = "Amount";
    private static final String DEBTOR = "Debtor";
    private static final String CREDITOR = "Creditor";
    private static final String USERS_SET = "Users' set";
    private static final String DEBT_RECORD = "Debt record";
    private static final String CANNOT_BE_THE_SAME_USER = "Debtor and creditor cannot be the same user";
    private static final String MUST_BE_RELATED = "Both debtor and creditor must be related";

    protected final Set<User> users;
    protected final DebtRecord debtRecord;

    /**
     * Constructs a Relation with the specified users and debt record.
     *
     * @param users      the set of users involved in the relation (must not be null or empty)
     * @param debtRecord the debt record to manage debts between the users (must not be null)
     * @throws IllegalArgumentException if the users set is null or empty, or if the debt record is null
     */
    public Relation(Set<User> users, DebtRecord debtRecord) {
        this.users = ValidationUtility.requireNonEmptyOrNull(users, USERS_SET);
        this.debtRecord = ValidationUtility.requireNonNull(debtRecord, DEBT_RECORD);
    }

    @Override
    public void addDebt(User debtor, User creditor, double amount) {
        ValidationUtility.requirePositive(amount, AMOUNT);
        validateUsers(debtor, creditor);
        debtRecord.addDebt(debtor, creditor, amount);
    }

    @Override
    public double getDebt(User debtor, User creditor) {
        validateUsers(debtor, creditor);
        return debtRecord.getDebt(debtor, creditor);
    }

    private void validateUsers(User debtor, User creditor) {
        ValidationUtility.requireNonNull(debtor, DEBTOR);
        ValidationUtility.requireNonNull(creditor, CREDITOR);
        if (debtor.equals(creditor)) {
            throw new InvalidRelationStateException(CANNOT_BE_THE_SAME_USER);
        }
        if (!users.contains(debtor) || !users.contains(creditor)) {
            throw new InvalidRelationStateException(MUST_BE_RELATED);
        }
    }
}
