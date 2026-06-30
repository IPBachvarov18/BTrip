package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.math.BigDecimal;

import bg.f113493.travelexpenses.model.CurrencyRate;

/**
 * Handles SQLite operations related to downloaded currency rates.
 */
public class CurrencyRateRepository extends BaseTravelExpensesRepository {

    public CurrencyRateRepository(Context context) {
        super(context);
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
}
