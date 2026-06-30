package bg.f113493.travelexpenses.data;

import android.content.Context;
import android.database.Cursor;

import java.math.BigDecimal;

abstract class BaseTravelExpensesRepository {
    protected final TravelExpensesDatabaseHelper databaseHelper;

    protected BaseTravelExpensesRepository(Context context) {
        databaseHelper = new TravelExpensesDatabaseHelper(context.getApplicationContext());
    }

    protected BigDecimal readDecimal(Cursor cursor, String columnName) {
        return new BigDecimal(cursor.getString(cursor.getColumnIndexOrThrow(columnName)));
    }
}
