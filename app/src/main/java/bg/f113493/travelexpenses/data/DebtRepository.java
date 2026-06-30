package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.ExpenseAllocation;

/**
 * Handles SQLite operations related to debt allocations.
 */
public class DebtRepository extends BaseTravelExpensesRepository {

    public DebtRepository(Context context) {
        super(context);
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

    public synchronized void updateAllocationAsSettled(long allocationId, long settledAt, String settledNote) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues settledValues = new ContentValues();
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED, 1);
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_AT, settledAt);
        settledValues.put(TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_NOTE, settledNote);

        database.update(
                TravelExpensesContract.ExpenseAllocations.TABLE_NAME,
                settledValues,
                TravelExpensesContract.ExpenseAllocations._ID + " = ?",
                new String[]{String.valueOf(allocationId)}
        );
    }
}
