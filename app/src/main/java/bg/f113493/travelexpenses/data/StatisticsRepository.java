package bg.f113493.travelexpenses.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.CategorySpendingStatistic;
import bg.f113493.travelexpenses.model.ParticipantCategoryStatistic;

/**
 * Handles SQLite aggregate queries used by the statistics screen.
 */
public class StatisticsRepository extends BaseTravelExpensesRepository {

    public StatisticsRepository(Context context) {
        super(context);
    }

    public List<ParticipantCategoryStatistic> getPaidStatisticsForTripCategory(
            long tripId,
            long categoryId,
            String paymentMethodCode
    ) {
        List<String> queryArguments = new ArrayList<>();
        queryArguments.add(String.valueOf(tripId));

        StringBuilder query = new StringBuilder();
        query.append("SELECT payers.").append(TravelExpensesContract.TripParticipants._ID).append(" AS participant_id, ")
                .append("payers.").append(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME).append(" AS participant_display_name, ")
                .append("SUM(CAST(expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" AS REAL)) AS total_amount ")
                .append("FROM ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("JOIN ").append(TravelExpensesContract.TripParticipants.TABLE_NAME).append(" payers ")
                .append("ON payers.").append(TravelExpensesContract.TripParticipants._ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ");
        appendCategoryFilter(query, queryArguments, categoryId, "expenses");
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append("GROUP BY payers.").append(TravelExpensesContract.TripParticipants._ID).append(", ")
                .append("payers.").append(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME).append(" ")
                .append("ORDER BY total_amount DESC");

        return readParticipantCategoryStatistics(query.toString(), queryArguments);
    }

    public List<ParticipantCategoryStatistic> getShareStatisticsForTripCategory(
            long tripId,
            long categoryId,
            String paymentMethodCode
    ) {
        List<String> queryArguments = new ArrayList<>();
        StringBuilder query = new StringBuilder();

        query.append("SELECT participant_id, participant_display_name, SUM(amount) AS total_amount FROM (");
        query.append("SELECT payers.").append(TravelExpensesContract.TripParticipants._ID).append(" AS participant_id, ")
                .append("payers.").append(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME).append(" AS participant_display_name, ")
                .append("(CAST(expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" AS REAL) ")
                .append("- COALESCE(SUM(CAST(allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT).append(" AS REAL)), 0)) AS amount ")
                .append("FROM ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("JOIN ").append(TravelExpensesContract.TripParticipants.TABLE_NAME).append(" payers ")
                .append("ON payers.").append(TravelExpensesContract.TripParticipants._ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID).append(" ")
                .append("LEFT JOIN ").append(TravelExpensesContract.ExpenseAllocations.TABLE_NAME).append(" allocations ")
                .append("ON allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses._ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ");
        queryArguments.add(String.valueOf(tripId));
        appendCategoryFilter(query, queryArguments, categoryId, "expenses");
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append("GROUP BY expenses.").append(TravelExpensesContract.TripExpenses._ID).append(", ")
                .append("payers.").append(TravelExpensesContract.TripParticipants._ID).append(", ")
                .append("payers.").append(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME).append(", ")
                .append("expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" ");

        query.append("UNION ALL ");
        query.append("SELECT debtors.").append(TravelExpensesContract.TripParticipants._ID).append(" AS participant_id, ")
                .append("debtors.").append(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME).append(" AS participant_display_name, ")
                .append("CAST(allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT).append(" AS REAL) AS amount ")
                .append("FROM ").append(TravelExpensesContract.ExpenseAllocations.TABLE_NAME).append(" allocations ")
                .append("JOIN ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("ON expenses.").append(TravelExpensesContract.TripExpenses._ID).append(" = allocations.")
                .append(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID).append(" ")
                .append("JOIN ").append(TravelExpensesContract.TripParticipants.TABLE_NAME).append(" debtors ")
                .append("ON debtors.").append(TravelExpensesContract.TripParticipants._ID).append(" = allocations.")
                .append(TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ");
        queryArguments.add(String.valueOf(tripId));
        appendCategoryFilter(query, queryArguments, categoryId, "expenses");
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append(") participant_amounts ")
                .append("GROUP BY participant_id, participant_display_name ")
                .append("HAVING total_amount > 0 ")
                .append("ORDER BY total_amount DESC");

        return readParticipantCategoryStatistics(query.toString(), queryArguments);
    }

    public List<CategorySpendingStatistic> getCategoryStatisticsForTrip(long tripId, String paymentMethodCode) {
        List<String> queryArguments = new ArrayList<>();
        queryArguments.add(String.valueOf(tripId));

        StringBuilder query = new StringBuilder();
        query.append("SELECT categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" AS category_id, ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME).append(" AS category_name, ")
                .append("SUM(CAST(expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" AS REAL)) AS total_amount ")
                .append("FROM ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("JOIN ").append(TravelExpensesContract.TripExpenseCategories.TABLE_NAME).append(" categories ")
                .append("ON categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ");
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append("GROUP BY categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(", ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME).append(" ")
                .append("ORDER BY total_amount DESC");

        return readCategorySpendingStatistics(query.toString(), queryArguments);
    }

    public List<CategorySpendingStatistic> getCategoryShareStatisticsForParticipant(
            long tripId,
            long participantId,
            String paymentMethodCode
    ) {
        List<String> queryArguments = new ArrayList<>();
        StringBuilder query = new StringBuilder();

        query.append("SELECT category_id, category_name, SUM(amount) AS total_amount FROM (");
        query.append("SELECT categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" AS category_id, ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME).append(" AS category_name, ")
                .append("(CAST(expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" AS REAL) ")
                .append("- COALESCE(SUM(CAST(allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT).append(" AS REAL)), 0)) AS amount ")
                .append("FROM ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("JOIN ").append(TravelExpensesContract.TripExpenseCategories.TABLE_NAME).append(" categories ")
                .append("ON categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID).append(" ")
                .append("LEFT JOIN ").append(TravelExpensesContract.ExpenseAllocations.TABLE_NAME).append(" allocations ")
                .append("ON allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses._ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ")
                .append("AND expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID).append(" = ? ");
        queryArguments.add(String.valueOf(tripId));
        queryArguments.add(String.valueOf(participantId));
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append("GROUP BY expenses.").append(TravelExpensesContract.TripExpenses._ID).append(", ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(", ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME).append(", ")
                .append("expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT).append(" ");

        query.append("UNION ALL ");
        query.append("SELECT categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" AS category_id, ")
                .append("categories.").append(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME).append(" AS category_name, ")
                .append("CAST(allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT).append(" AS REAL) AS amount ")
                .append("FROM ").append(TravelExpensesContract.ExpenseAllocations.TABLE_NAME).append(" allocations ")
                .append("JOIN ").append(TravelExpensesContract.TripExpenses.TABLE_NAME).append(" expenses ")
                .append("ON expenses.").append(TravelExpensesContract.TripExpenses._ID).append(" = allocations.")
                .append(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID).append(" ")
                .append("JOIN ").append(TravelExpensesContract.TripExpenseCategories.TABLE_NAME).append(" categories ")
                .append("ON categories.").append(TravelExpensesContract.TripExpenseCategories._ID).append(" = expenses.")
                .append(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID).append(" ")
                .append("WHERE expenses.").append(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID).append(" = ? ")
                .append("AND allocations.").append(TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID).append(" = ? ");
        queryArguments.add(String.valueOf(tripId));
        queryArguments.add(String.valueOf(participantId));
        appendPaymentMethodFilter(query, queryArguments, paymentMethodCode, "expenses");
        query.append(") category_amounts ")
                .append("GROUP BY category_id, category_name ")
                .append("HAVING total_amount > 0 ")
                .append("ORDER BY total_amount DESC");

        return readCategorySpendingStatistics(query.toString(), queryArguments);
    }

    private void appendCategoryFilter(
            StringBuilder query,
            List<String> queryArguments,
            long categoryId,
            String expenseTableAlias
    ) {
        if (categoryId <= 0) {
            return;
        }

        query.append("AND ")
                .append(expenseTableAlias)
                .append(".")
                .append(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID)
                .append(" = ? ");
        queryArguments.add(String.valueOf(categoryId));
    }

    private void appendPaymentMethodFilter(
            StringBuilder query,
            List<String> queryArguments,
            String paymentMethodCode,
            String expenseTableAlias
    ) {
        if (paymentMethodCode == null || paymentMethodCode.trim().isEmpty()) {
            return;
        }

        query.append("AND ")
                .append(expenseTableAlias)
                .append(".")
                .append(TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE)
                .append(" = ? ");
        queryArguments.add(paymentMethodCode);
    }

    private List<ParticipantCategoryStatistic> readParticipantCategoryStatistics(
            String query,
            List<String> queryArguments
    ) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<ParticipantAmountRow> amountRows = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        Cursor cursor = database.rawQuery(query, queryArguments.toArray(new String[0]));

        try {
            while (cursor.moveToNext()) {
                BigDecimal participantAmount = BigDecimal.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")))
                        .setScale(2, RoundingMode.HALF_UP);
                if (participantAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                amountRows.add(new ParticipantAmountRow(
                        cursor.getLong(cursor.getColumnIndexOrThrow("participant_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("participant_display_name")),
                        participantAmount
                ));
                totalAmount = totalAmount.add(participantAmount);
            }
        } finally {
            cursor.close();
        }

        List<ParticipantCategoryStatistic> statistics = new ArrayList<>();
        for (ParticipantAmountRow amountRow : amountRows) {
            statistics.add(new ParticipantCategoryStatistic(
                    amountRow.participantId,
                    amountRow.participantDisplayName,
                    amountRow.amount,
                    totalAmount
            ));
        }

        return statistics;
    }

    private List<CategorySpendingStatistic> readCategorySpendingStatistics(
            String query,
            List<String> queryArguments
    ) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<CategoryAmountRow> amountRows = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        Cursor cursor = database.rawQuery(query, queryArguments.toArray(new String[0]));

        try {
            while (cursor.moveToNext()) {
                BigDecimal categoryAmount = BigDecimal.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")))
                        .setScale(2, RoundingMode.HALF_UP);
                if (categoryAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                amountRows.add(new CategoryAmountRow(
                        cursor.getString(cursor.getColumnIndexOrThrow("category_name")),
                        categoryAmount
                ));
                totalAmount = totalAmount.add(categoryAmount);
            }
        } finally {
            cursor.close();
        }

        List<CategorySpendingStatistic> statistics = new ArrayList<>();
        for (CategoryAmountRow amountRow : amountRows) {
            statistics.add(new CategorySpendingStatistic(
                    amountRow.categoryName,
                    amountRow.amount,
                    totalAmount
            ));
        }

        return statistics;
    }

    private static final class ParticipantAmountRow {
        private final long participantId;
        private final String participantDisplayName;
        private final BigDecimal amount;

        private ParticipantAmountRow(long participantId, String participantDisplayName, BigDecimal amount) {
            this.participantId = participantId;
            this.participantDisplayName = participantDisplayName;
            this.amount = amount;
        }
    }

    private static final class CategoryAmountRow {
        private final String categoryName;
        private final BigDecimal amount;

        private CategoryAmountRow(String categoryName, BigDecimal amount) {
            this.categoryName = categoryName;
            this.amount = amount;
        }
    }
}
