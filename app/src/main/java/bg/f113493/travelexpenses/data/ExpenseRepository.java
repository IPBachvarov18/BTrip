package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.TripExpense;

/**
 * Handles SQLite operations related to expenses and their stored allocations.
 */
public class ExpenseRepository extends BaseTravelExpensesRepository {

    public ExpenseRepository(Context context) {
        super(context);
    }

    public List<TripExpense> getExpensesForTrip(long tripId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<TripExpense> expenses = new ArrayList<>();

        String query = "SELECT expenses." + TravelExpensesContract.TripExpenses._ID + " AS expense_id, "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY + ", "
                + "participants." + TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " AS payer_display_name, "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " AS category_code, "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME + " AS category_name "
                + "FROM " + TravelExpensesContract.TripExpenses.TABLE_NAME + " expenses "
                + "JOIN " + TravelExpensesContract.TripParticipants.TABLE_NAME + " participants "
                + "ON participants." + TravelExpensesContract.TripParticipants._ID + " = expenses."
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + " "
                + "JOIN " + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + " categories "
                + "ON categories." + TravelExpensesContract.TripExpenseCategories._ID + " = expenses."
                + TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID + " "
                + "WHERE expenses." + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + " = ? "
                + "ORDER BY expenses." + TravelExpensesContract.TripExpenses._ID + " DESC";

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(tripId)});

        try {
            while (cursor.moveToNext()) {
                expenses.add(readTripExpenseFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }

        return expenses;
    }

    public TripExpense getExpenseById(long expenseId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        String query = "SELECT expenses." + TravelExpensesContract.TripExpenses._ID + " AS expense_id, "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE + ", "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY + ", "
                + "participants." + TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " AS payer_display_name, "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " AS category_code, "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME + " AS category_name "
                + "FROM " + TravelExpensesContract.TripExpenses.TABLE_NAME + " expenses "
                + "JOIN " + TravelExpensesContract.TripParticipants.TABLE_NAME + " participants "
                + "ON participants." + TravelExpensesContract.TripParticipants._ID + " = expenses."
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + " "
                + "JOIN " + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + " categories "
                + "ON categories." + TravelExpensesContract.TripExpenseCategories._ID + " = expenses."
                + TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID + " "
                + "WHERE expenses." + TravelExpensesContract.TripExpenses._ID + " = ? "
                + "LIMIT 1";

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(expenseId)});

        try {
            if (cursor.moveToFirst()) {
                return readTripExpenseFromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Long> getSharedParticipantIdsForExpense(long expenseId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<Long> participantIds = new ArrayList<>();
        Cursor cursor = database.query(
                TravelExpensesContract.ExpenseAllocations.TABLE_NAME,
                new String[]{TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID},
                TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + " = ?",
                new String[]{String.valueOf(expenseId)},
                null,
                null,
                null
        );

        try {
            while (cursor.moveToNext()) {
                participantIds.add(cursor.getLong(cursor.getColumnIndexOrThrow(
                        TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID
                )));
            }
        } finally {
            cursor.close();
        }

        return participantIds;
    }

    public synchronized long createExpenseWithAllocations(
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal euroAmount,
            String payerCurrencyCode,
            BigDecimal exchangeRateToEuro,
            List<ExpenseAllocationRecord> allocationRecords
    ) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();

        database.beginTransaction();
        try {
            long categoryId = findOrCreateExpenseCategory(database, tripId, categoryCode, categoryName);
            long expenseId = insertExpense(
                    database,
                    tripId,
                    payerParticipantId,
                    categoryId,
                    description,
                    originalAmount,
                    originalCurrencyCode,
                    paymentMethodCode,
                    euroAmount,
                    payerCurrencyCode,
                    exchangeRateToEuro
            );
            insertAllocationRecords(database, expenseId, tripId, allocationRecords);
            database.setTransactionSuccessful();
            return expenseId;
        } finally {
            database.endTransaction();
        }
    }

    public synchronized void updateExpenseWithAllocations(
            long expenseId,
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal euroAmount,
            String payerCurrencyCode,
            BigDecimal exchangeRateToEuro,
            List<ExpenseAllocationRecord> allocationRecords
    ) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();

        database.beginTransaction();
        try {
            long categoryId = findOrCreateExpenseCategory(database, tripId, categoryCode, categoryName);
            ContentValues expenseValues = new ContentValues();
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID, payerParticipantId);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID, categoryId);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION, description);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT, originalAmount.toPlainString());
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE, originalCurrencyCode);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE, paymentMethodCode);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT, euroAmount.toPlainString());
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE, payerCurrencyCode);
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY, exchangeRateToEuro.toPlainString());

            database.update(
                    TravelExpensesContract.TripExpenses.TABLE_NAME,
                    expenseValues,
                    TravelExpensesContract.TripExpenses._ID + " = ? AND "
                            + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + " = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(tripId)}
            );

            deleteAllocationsForExpense(database, expenseId);
            insertAllocationRecords(database, expenseId, tripId, allocationRecords);
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    public synchronized void deleteExpense(long expenseId) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();

        database.beginTransaction();
        try {
            deleteAllocationsForExpense(database, expenseId);
            database.delete(
                    TravelExpensesContract.TripExpenses.TABLE_NAME,
                    TravelExpensesContract.TripExpenses._ID + " = ?",
                    new String[]{String.valueOf(expenseId)}
            );
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    private long findOrCreateExpenseCategory(SQLiteDatabase database, long tripId, String categoryCode, String categoryName) {
        Cursor cursor = database.query(
                TravelExpensesContract.TripExpenseCategories.TABLE_NAME,
                new String[]{TravelExpensesContract.TripExpenseCategories._ID},
                TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID + " = ? AND "
                        + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " = ?",
                new String[]{String.valueOf(tripId), categoryCode},
                null,
                null,
                null,
                "1"
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenseCategories._ID));
            }
        } finally {
            cursor.close();
        }

        ContentValues categoryValues = new ContentValues();
        categoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID, tripId);
        categoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_CODE, categoryCode);
        categoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME, categoryName);
        categoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_DESCRIPTION, categoryName);
        return database.insertOrThrow(TravelExpensesContract.TripExpenseCategories.TABLE_NAME, null, categoryValues);
    }

    private long insertExpense(
            SQLiteDatabase database,
            long tripId,
            long payerParticipantId,
            long categoryId,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal euroAmount,
            String payerCurrencyCode,
            BigDecimal exchangeRateToEuro
    ) {
        ContentValues expenseValues = new ContentValues();
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID, tripId);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID, payerParticipantId);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID, categoryId);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION, description);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT, originalAmount.toPlainString());
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE, originalCurrencyCode);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE, paymentMethodCode);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT, euroAmount.toPlainString());
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE, payerCurrencyCode);
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY, exchangeRateToEuro.toPlainString());
        expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_CREATED_AT, System.currentTimeMillis());
        return database.insertOrThrow(TravelExpensesContract.TripExpenses.TABLE_NAME, null, expenseValues);
    }

    private void insertAllocationRecords(
            SQLiteDatabase database,
            long expenseId,
            long tripId,
            List<ExpenseAllocationRecord> allocationRecords
    ) {
        if (allocationRecords == null) {
            return;
        }

        for (ExpenseAllocationRecord allocationRecord : allocationRecords) {
            insertAllocation(database, expenseId, tripId, allocationRecord);
        }
    }

    private void insertAllocation(
            SQLiteDatabase database,
            long expenseId,
            long tripId,
            ExpenseAllocationRecord allocationRecord
    ) {
        ContentValues allocationValues = new ContentValues();
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID, expenseId);
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID, tripId);
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID, allocationRecord.getDebtorParticipantId());
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT, allocationRecord.getAmount().toPlainString());
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_CURRENCY_CODE, "EUR");
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED, 0);
        database.insertOrThrow(TravelExpensesContract.ExpenseAllocations.TABLE_NAME, null, allocationValues);
    }

    private void deleteAllocationsForExpense(SQLiteDatabase database, long expenseId) {
        database.delete(
                TravelExpensesContract.ExpenseAllocations.TABLE_NAME,
                TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + " = ?",
                new String[]{String.valueOf(expenseId)}
        );
    }

    private TripExpense readTripExpenseFromCursor(Cursor cursor) {
        return new TripExpense(
                cursor.getLong(cursor.getColumnIndexOrThrow("expense_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow("category_code")),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow("category_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("payer_display_name")),
                readDecimal(cursor, TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE)),
                readDecimal(cursor, TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE)),
                readDecimal(cursor, TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY)
        );
    }
}
