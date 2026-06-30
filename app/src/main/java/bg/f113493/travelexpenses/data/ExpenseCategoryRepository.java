package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.ExpenseCategoryOption;

/**
 * Handles SQLite operations related to expense categories.
 */
public class ExpenseCategoryRepository extends BaseTravelExpensesRepository {

    public ExpenseCategoryRepository(Context context) {
        super(context);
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

    public ExpenseCategoryOption findGlobalExpenseCategoryByName(String categoryName) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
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
                return readGlobalExpenseCategoryFromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public ExpenseCategoryOption findGlobalExpenseCategoryByCode(String categoryCode) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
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
                return readGlobalExpenseCategoryFromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public synchronized ExpenseCategoryOption insertGlobalExpenseCategory(String categoryCode, String categoryName) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues categoryValues = new ContentValues();
        categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE, categoryCode);
        categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME, categoryName);
        categoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION, categoryName);

        long categoryId = database.insertOrThrow(TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME, null, categoryValues);
        return new ExpenseCategoryOption(categoryId, categoryCode, categoryName);
    }

    public synchronized ExpenseCategoryOption updateGlobalAndTripCategoryNames(
            String categoryCode,
            String categoryName,
            long categoryId
    ) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        database.beginTransaction();
        try {
            ContentValues globalCategoryValues = new ContentValues();
            globalCategoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME, categoryName);
            globalCategoryValues.put(TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION, categoryName);
            database.update(
                    TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                    globalCategoryValues,
                    TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " = ?",
                    new String[]{categoryCode}
            );

            ContentValues tripCategoryValues = new ContentValues();
            tripCategoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_NAME, categoryName);
            tripCategoryValues.put(TravelExpensesContract.TripExpenseCategories.COLUMN_DESCRIPTION, categoryName);
            database.update(
                    TravelExpensesContract.TripExpenseCategories.TABLE_NAME,
                    tripCategoryValues,
                    TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " = ?",
                    new String[]{categoryCode}
            );

            database.setTransactionSuccessful();
            return new ExpenseCategoryOption(categoryId, categoryCode, categoryName);
        } finally {
            database.endTransaction();
        }
    }

    public synchronized boolean deleteGlobalExpenseCategoryByCode(String categoryCode) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        int deletedRows = database.delete(
                TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME,
                TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " = ?",
                new String[]{categoryCode}
        );
        return deletedRows > 0;
    }

    private ExpenseCategoryOption readGlobalExpenseCategoryFromCursor(Cursor cursor) {
        return new ExpenseCategoryOption(
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories._ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME))
        );
    }
}
