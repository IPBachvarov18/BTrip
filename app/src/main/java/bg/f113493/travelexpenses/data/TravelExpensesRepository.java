package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.CategorySpendingStatistic;
import bg.f113493.travelexpenses.model.CurrencyRate;
import bg.f113493.travelexpenses.model.ExpenseAllocation;
import bg.f113493.travelexpenses.model.ExpenseCategoryOption;
import bg.f113493.travelexpenses.model.ParticipantCategoryStatistic;
import bg.f113493.travelexpenses.model.Trip;
import bg.f113493.travelexpenses.model.TripExpense;
import bg.f113493.travelexpenses.model.TripParticipant;

/**
 * Provides named database operations used by the activities, fragments and service.
 */
public class TravelExpensesRepository {
    private final TravelExpensesDatabaseHelper databaseHelper;

    public TravelExpensesRepository(Context context) {
        databaseHelper = new TravelExpensesDatabaseHelper(context.getApplicationContext());
    }

    public synchronized long createTrip(
            String title,
            String destination,
            String startDate,
            String endDate,
            String description
    ) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TravelExpensesContract.Trips.COLUMN_TITLE, title);
        values.put(TravelExpensesContract.Trips.COLUMN_DESTINATION, destination);
        values.put(TravelExpensesContract.Trips.COLUMN_START_DATE, startDate);
        values.put(TravelExpensesContract.Trips.COLUMN_END_DATE, endDate);
        values.put(TravelExpensesContract.Trips.COLUMN_DESCRIPTION, description);
        return database.insertOrThrow(TravelExpensesContract.Trips.TABLE_NAME, null, values);
    }

    public List<Trip> getAllTrips() {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<Trip> trips = new ArrayList<>();

        Cursor cursor = database.query(
                TravelExpensesContract.Trips.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                TravelExpensesContract.Trips._ID + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                trips.add(readTripFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }

        return trips;
    }

    public synchronized long createTripParticipant(
            long tripId,
            String displayName,
            String preferredCurrencyCode,
            boolean guest
    ) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID, tripId);
        values.put(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME, displayName);
        values.put(TravelExpensesContract.TripParticipants.COLUMN_PREFERRED_CURRENCY_CODE, preferredCurrencyCode);
        values.put(TravelExpensesContract.TripParticipants.COLUMN_IS_GUEST, guest ? 1 : 0);
        return database.insertOrThrow(TravelExpensesContract.TripParticipants.TABLE_NAME, null, values);
    }

    public Trip getTripById(long tripId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        Cursor cursor = database.query(
                TravelExpensesContract.Trips.TABLE_NAME,
                null,
                TravelExpensesContract.Trips._ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return readTripFromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<TripParticipant> getParticipantsForTrip(long tripId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<TripParticipant> participants = new ArrayList<>();

        Cursor cursor = database.query(
                TravelExpensesContract.TripParticipants.TABLE_NAME,
                null,
                TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)},
                null,
                null,
                TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " ASC"
        );

        try {
            while (cursor.moveToNext()) {
                participants.add(readParticipantFromCursor(cursor));
            }
        } finally {
            cursor.close();
        }

        return participants;
    }

    public int getParticipantCountForTrip(long tripId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) AS participant_count FROM " + TravelExpensesContract.TripParticipants.TABLE_NAME
                        + " WHERE " + TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)}
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndexOrThrow("participant_count"));
            }
            return 0;
        } finally {
            cursor.close();
        }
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

    public synchronized long createExpenseWithSelectedParticipants(
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal exchangeRateToEuro,
            List<Long> sharedParticipantIds
    ) {
        BigDecimal euroAmount = originalAmount.multiply(exchangeRateToEuro).setScale(2, RoundingMode.HALF_UP);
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
                    "EUR",
                    exchangeRateToEuro
            );

            insertSelectedParticipantAllocations(
                    database,
                    sharedParticipantIds,
                    expenseId,
                    tripId,
                    payerParticipantId,
                    euroAmount
            );
            database.setTransactionSuccessful();
            return expenseId;
        } finally {
            database.endTransaction();
        }
    }

    public synchronized void updateExpenseWithSelectedParticipants(
            long expenseId,
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal exchangeRateToEuro,
            List<Long> sharedParticipantIds
    ) {
        BigDecimal euroAmount = originalAmount.multiply(exchangeRateToEuro).setScale(2, RoundingMode.HALF_UP);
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
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE, "EUR");
            expenseValues.put(TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY, exchangeRateToEuro.toPlainString());

            database.update(
                    TravelExpensesContract.TripExpenses.TABLE_NAME,
                    expenseValues,
                    TravelExpensesContract.TripExpenses._ID + " = ? AND "
                            + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + " = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(tripId)}
            );

            deleteAllocationsForExpense(database, expenseId);
            insertSelectedParticipantAllocations(
                    database,
                    sharedParticipantIds,
                    expenseId,
                    tripId,
                    payerParticipantId,
                    euroAmount
            );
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

    public List<ExpenseAllocation> getOpenDebtAllocationsForTrip(long tripId) {
        return getDebtAllocationsForTrip(tripId, false);
    }

    public List<ExpenseAllocation> getDebtAllocationsForTrip(long tripId, boolean settled) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<ExpenseAllocation> allocations = new ArrayList<>();
        String settledValue = settled ? "1" : "0";

        String query = "SELECT allocations." + TravelExpensesContract.ExpenseAllocations._ID + " AS allocation_id, "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + ", "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID + ", "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID + ", "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT + ", "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_CURRENCY_CODE + ", "
                + "allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED + ", "
                + "debtors." + TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " AS debtor_display_name, "
                + "payers." + TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " AS payer_display_name, "
                + "expenses." + TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION + " AS expense_description "
                + "FROM " + TravelExpensesContract.ExpenseAllocations.TABLE_NAME + " allocations "
                + "JOIN " + TravelExpensesContract.TripExpenses.TABLE_NAME + " expenses "
                + "ON expenses." + TravelExpensesContract.TripExpenses._ID + " = allocations."
                + TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + " "
                + "JOIN " + TravelExpensesContract.TripParticipants.TABLE_NAME + " debtors "
                + "ON debtors." + TravelExpensesContract.TripParticipants._ID + " = allocations."
                + TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID + " "
                + "JOIN " + TravelExpensesContract.TripParticipants.TABLE_NAME + " payers "
                + "ON payers." + TravelExpensesContract.TripParticipants._ID + " = expenses."
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + " "
                + "WHERE allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID + " = ? "
                + "AND allocations." + TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED + " = ? "
                + "ORDER BY allocations." + TravelExpensesContract.ExpenseAllocations._ID + " DESC";

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(tripId), settledValue});

        try {
            while (cursor.moveToNext()) {
                allocations.add(new ExpenseAllocation(
                        cursor.getLong(cursor.getColumnIndexOrThrow("allocation_id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID)),
                        readDecimal(cursor, TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.ExpenseAllocations.COLUMN_CURRENCY_CODE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED)) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow("debtor_display_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("payer_display_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("expense_description"))
                ));
            }
        } finally {
            cursor.close();
        }

        return allocations;
    }

    public BigDecimal getOpenDebtTotalForTrip(long tripId) {
        BigDecimal totalOpenDebtAmount = BigDecimal.ZERO;
        List<ExpenseAllocation> openAllocations = getOpenDebtAllocationsForTrip(tripId);
        for (ExpenseAllocation allocation : openAllocations) {
            totalOpenDebtAmount = totalOpenDebtAmount.add(allocation.getAmount());
        }
        return totalOpenDebtAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public List<ExpenseCategoryOption> getExpenseCategoryOptionsForTrip(long tripId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<ExpenseCategoryOption> categoryOptions = new ArrayList<>();

        String query = "SELECT categories." + TravelExpensesContract.TripExpenseCategories._ID + ", "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + ", "
                + "categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME + " "
                + "FROM " + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + " categories "
                + "WHERE categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID + " = ? "
                + "ORDER BY categories." + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME;

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(tripId)});

        try {
            while (cursor.moveToNext()) {
                categoryOptions.add(new ExpenseCategoryOption(
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenseCategories._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenseCategories.COLUMN_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME))
                ));
            }
        } finally {
            cursor.close();
        }

        return categoryOptions;
    }

    public List<ExpenseCategoryOption> getGlobalExpenseCategoryOptions() {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<ExpenseCategoryOption> categoryOptions = new ArrayList<>();

        Cursor cursor = database.query(
                TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                new String[]{
                        TravelExpensesContract.GlobalExpenseCategories._ID,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME
                },
                null,
                null,
                null,
                null,
                TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME + " ASC"
        );

        try {
            while (cursor.moveToNext()) {
                categoryOptions.add(new ExpenseCategoryOption(
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME))
                ));
            }
        } finally {
            cursor.close();
        }

        return categoryOptions;
    }

    public synchronized ExpenseCategoryOption createGlobalExpenseCategory(String categoryName) {
        String trimmedCategoryName = categoryName.trim();
        SQLiteDatabase database = databaseHelper.getWritableDatabase();

        database.beginTransaction();
        try {
            ExpenseCategoryOption existingCategory = findGlobalExpenseCategoryByName(database, trimmedCategoryName);
            if (existingCategory != null) {
                database.setTransactionSuccessful();
                return existingCategory;
            }

            String categoryCode = "CUSTOM_" + System.currentTimeMillis();
            ContentValues categoryValues = new ContentValues();
            categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE, categoryCode);
            categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME, trimmedCategoryName);
            categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION, trimmedCategoryName);

            long categoryId = database.insertOrThrow(TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME, null, categoryValues);
            database.setTransactionSuccessful();
            return new ExpenseCategoryOption(categoryId, categoryCode, trimmedCategoryName);
        } finally {
            database.endTransaction();
        }
    }

    public synchronized ExpenseCategoryOption updateGlobalExpenseCategory(String categoryCode, String categoryName) {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            return null;
        }
        if (categoryName == null) {
            return null;
        }

        String trimmedCategoryName = categoryName.trim();
        if (trimmedCategoryName.isEmpty()) {
            return null;
        }

        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        database.beginTransaction();
        try {
            ExpenseCategoryOption currentCategory = findGlobalExpenseCategoryByCode(database, categoryCode);
            if (currentCategory == null) {
                return null;
            }

            ExpenseCategoryOption matchingCategory = findGlobalExpenseCategoryByName(database, trimmedCategoryName);
            if (matchingCategory != null && !matchingCategory.getCode().equals(categoryCode)) {
                return null;
            }

            ContentValues categoryValues = new ContentValues();
            categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME, trimmedCategoryName);
            categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION, trimmedCategoryName);
            database.update(
                    TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                    categoryValues,
                    TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " = ?",
                    new String[]{categoryCode}
            );

            ContentValues tripCategoryValues = new ContentValues();
            tripCategoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME, trimmedCategoryName);
            tripCategoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_DESCRIPTION, trimmedCategoryName);
            database.update(
                    TravelExpensesContract.TripExpenseCategories.TABLE_NAME,
                    tripCategoryValues,
                    TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " = ?",
                    new String[]{categoryCode}
            );

            database.setTransactionSuccessful();
            return new ExpenseCategoryOption(currentCategory.getId(), categoryCode, trimmedCategoryName);
        } finally {
            database.endTransaction();
        }
    }

    public synchronized boolean deleteGlobalExpenseCategory(String categoryCode) {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        int deletedRows = database.delete(
                TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " = ?",
                new String[]{categoryCode}
        );
        return deletedRows > 0;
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

    public synchronized void markAllocationAsSettled(long allocationId) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues settledValues = new ContentValues();
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED, 1);
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_AT, System.currentTimeMillis());
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_NOTE, "Settled in the mobile app.");

        database.update(
                TravelExpensesContract.ExpenseAllocations.TABLE_NAME,
                settledValues,
                TravelExpensesContract.ExpenseAllocations._ID + " = ?",
                new String[]{String.valueOf(allocationId)}
        );
    }

    public synchronized void saveCurrencyRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal exchangeRate) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TravelExpensesContract.CurrencyRates.COLUMN_BASE_CURRENCY_CODE, baseCurrencyCode);
        values.put(TravelExpensesContract.CurrencyRates.COLUMN_TARGET_CURRENCY_CODE, targetCurrencyCode);
        values.put(TravelExpensesContract.CurrencyRates.COLUMN_EXCHANGE_RATE, exchangeRate.toPlainString());
        values.put(TravelExpensesContract.CurrencyRates.COLUMN_FETCHED_AT, System.currentTimeMillis());

        database.insertWithOnConflict(
                TravelExpensesContract.CurrencyRates.TABLE_NAME,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    public CurrencyRate getLatestCurrencyRate(String baseCurrencyCode, String targetCurrencyCode) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        Cursor cursor = database.query(
                TravelExpensesContract.CurrencyRates.TABLE_NAME,
                null,
                TravelExpensesContract.CurrencyRates.COLUMN_BASE_CURRENCY_CODE + " = ? AND "
                        + TravelExpensesContract.CurrencyRates.COLUMN_TARGET_CURRENCY_CODE + " = ?",
                new String[]{baseCurrencyCode, targetCurrencyCode},
                null,
                null,
                TravelExpensesContract.CurrencyRates.COLUMN_FETCHED_AT + " DESC",
                "1"
        );

        try {
            if (cursor.moveToFirst()) {
                return new CurrencyRate(
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.CurrencyRates.COLUMN_BASE_CURRENCY_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.CurrencyRates.COLUMN_TARGET_CURRENCY_CODE)),
                        readDecimal(cursor, TravelExpensesContract.CurrencyRates.COLUMN_EXCHANGE_RATE),
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.CurrencyRates.COLUMN_FETCHED_AT))
                );
            }
            return null;
        } finally {
            cursor.close();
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

    private ExpenseCategoryOption findGlobalExpenseCategoryByName(SQLiteDatabase database, String categoryName) {
        Cursor cursor = database.query(
                TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                new String[]{
                        TravelExpensesContract.GlobalExpenseCategories._ID,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME
                },
                TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME + " = ? COLLATE NOCASE",
                new String[]{categoryName},
                null,
                null,
                null,
                "1"
        );

        try {
            if (cursor.moveToFirst()) {
                return new ExpenseCategoryOption(
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME))
                );
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    private ExpenseCategoryOption findGlobalExpenseCategoryByCode(SQLiteDatabase database, String categoryCode) {
        Cursor cursor = database.query(
                TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                new String[]{
                        TravelExpensesContract.GlobalExpenseCategories._ID,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE,
                        TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME
                },
                TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " = ?",
                new String[]{categoryCode},
                null,
                null,
                null,
                "1"
        );

        try {
            if (cursor.moveToFirst()) {
                return new ExpenseCategoryOption(
                        cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME))
                );
            }
            return null;
        } finally {
            cursor.close();
        }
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

    private void insertSelectedParticipantAllocations(
            SQLiteDatabase database,
            List<Long> sharedParticipantIds,
            long expenseId,
            long tripId,
            long payerParticipantId,
            BigDecimal euroAmount
    ) {
        List<Long> debtorParticipantIds = new ArrayList<>();
        if (sharedParticipantIds == null) {
            return;
        }

        for (Long sharedParticipantId : sharedParticipantIds) {
            if (sharedParticipantId != null
                    && sharedParticipantId != payerParticipantId
                    && !debtorParticipantIds.contains(sharedParticipantId)) {
                debtorParticipantIds.add(sharedParticipantId);
            }
        }

        int debtorCount = debtorParticipantIds.size();
        if (debtorCount <= 0) {
            return;
        }

        int participantCount = debtorCount + 1;
        BigDecimal participantShare = euroAmount.divide(BigDecimal.valueOf(participantCount), 2, RoundingMode.HALF_UP);
        BigDecimal totalDebtAmount = euroAmount.subtract(participantShare);
        BigDecimal assignedDebtAmount = BigDecimal.ZERO;
        int processedDebtors = 0;

        for (Long debtorParticipantId : debtorParticipantIds) {
            processedDebtors++;
            BigDecimal allocationAmount = participantShare;
            if (processedDebtors == debtorCount) {
                allocationAmount = totalDebtAmount.subtract(assignedDebtAmount);
            }
            assignedDebtAmount = assignedDebtAmount.add(allocationAmount);
            insertAllocation(database, expenseId, tripId, debtorParticipantId, allocationAmount);
        }
    }

    private void insertAllocation(
            SQLiteDatabase database,
            long expenseId,
            long tripId,
            long debtorParticipantId,
            BigDecimal amount
    ) {
        ContentValues allocationValues = new ContentValues();
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID, expenseId);
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID, tripId);
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID, debtorParticipantId);
        allocationValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT, amount.toPlainString());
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

    private Trip readTripFromCursor(Cursor cursor) {
        return new Trip(
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips._ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips.COLUMN_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips.COLUMN_DESTINATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips.COLUMN_START_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips.COLUMN_END_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.Trips.COLUMN_DESCRIPTION))
        );
    }

    private TripParticipant readParticipantFromCursor(Cursor cursor) {
        return new TripParticipant(
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants._ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_PREFERRED_CURRENCY_CODE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_IS_GUEST)) == 1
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

    private BigDecimal readDecimal(Cursor cursor, String columnName) {
        return new BigDecimal(cursor.getString(cursor.getColumnIndexOrThrow(columnName)));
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
