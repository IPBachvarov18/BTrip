package bg.f113493.travelexpenses.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates and upgrades the local SQLite database for the travel expenses MVP.
 */
public class TravelExpensesDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "travel_expenses_f113493.db";
    private static final int DATABASE_VERSION = 3;

    public TravelExpensesDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase database) {
        super.onConfigure(database);
        database.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TravelExpensesContract.Trips.TABLE_NAME + " ("
                + TravelExpensesContract.Trips._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.Trips.COLUMN_TITLE + " TEXT NOT NULL, "
                + TravelExpensesContract.Trips.COLUMN_DESTINATION + " TEXT NOT NULL, "
                + TravelExpensesContract.Trips.COLUMN_START_DATE + " TEXT NOT NULL, "
                + TravelExpensesContract.Trips.COLUMN_END_DATE + " TEXT NOT NULL, "
                + TravelExpensesContract.Trips.COLUMN_DESCRIPTION + " TEXT)");

        database.execSQL("CREATE TABLE " + TravelExpensesContract.TripParticipants.TABLE_NAME + " ("
                + TravelExpensesContract.TripParticipants._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME + " TEXT NOT NULL, "
                + TravelExpensesContract.TripParticipants.COLUMN_PREFERRED_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.TripParticipants.COLUMN_IS_GUEST + " INTEGER NOT NULL DEFAULT 1 CHECK ("
                + TravelExpensesContract.TripParticipants.COLUMN_IS_GUEST + " IN (0, 1)), "
                + "FOREIGN KEY (" + TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID + ") REFERENCES "
                + TravelExpensesContract.Trips.TABLE_NAME + "(" + TravelExpensesContract.Trips._ID + ") ON DELETE CASCADE)");

        database.execSQL("CREATE TABLE " + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + " ("
                + TravelExpensesContract.TripExpenseCategories._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenseCategories.COLUMN_DESCRIPTION + " TEXT, "
                + "UNIQUE (" + TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID + ", "
                + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + "), "
                + "FOREIGN KEY (" + TravelExpensesContract.TripExpenseCategories.COLUMN_TRIP_ID + ") REFERENCES "
                + TravelExpensesContract.Trips.TABLE_NAME + "(" + TravelExpensesContract.Trips._ID + ") ON DELETE CASCADE)");

        createGlobalExpenseCategoriesTable(database);

        database.execSQL("CREATE TABLE " + TravelExpensesContract.TripExpenses.TABLE_NAME + " ("
                + TravelExpensesContract.TripExpenses._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_DESCRIPTION + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_AMOUNT + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_ORIGINAL_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE + " TEXT NOT NULL DEFAULT 'CASH', "
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_AMOUNT + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_PAYER_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY + " TEXT NOT NULL, "
                + TravelExpensesContract.TripExpenses.COLUMN_CREATED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + TravelExpensesContract.TripExpenses.COLUMN_TRIP_ID + ") REFERENCES "
                + TravelExpensesContract.Trips.TABLE_NAME + "(" + TravelExpensesContract.Trips._ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + TravelExpensesContract.TripExpenses.COLUMN_PAYER_PARTICIPANT_ID + ") REFERENCES "
                + TravelExpensesContract.TripParticipants.TABLE_NAME + "(" + TravelExpensesContract.TripParticipants._ID + "), "
                + "FOREIGN KEY (" + TravelExpensesContract.TripExpenses.COLUMN_CATEGORY_ID + ") REFERENCES "
                + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + "(" + TravelExpensesContract.TripExpenseCategories._ID + "))");

        database.execSQL("CREATE TABLE " + TravelExpensesContract.ExpenseAllocations.TABLE_NAME + " ("
                + TravelExpensesContract.ExpenseAllocations._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID + " INTEGER NOT NULL, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_AMOUNT + " TEXT NOT NULL, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED + " INTEGER NOT NULL DEFAULT 0 CHECK ("
                + TravelExpensesContract.ExpenseAllocations.COLUMN_IS_SETTLED + " IN (0, 1)), "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_AT + " INTEGER, "
                + TravelExpensesContract.ExpenseAllocations.COLUMN_SETTLED_NOTE + " TEXT, "
                + "FOREIGN KEY (" + TravelExpensesContract.ExpenseAllocations.COLUMN_EXPENSE_ID + ") REFERENCES "
                + TravelExpensesContract.TripExpenses.TABLE_NAME + "(" + TravelExpensesContract.TripExpenses._ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + TravelExpensesContract.ExpenseAllocations.COLUMN_TRIP_ID + ") REFERENCES "
                + TravelExpensesContract.Trips.TABLE_NAME + "(" + TravelExpensesContract.Trips._ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + TravelExpensesContract.ExpenseAllocations.COLUMN_DEBTOR_PARTICIPANT_ID + ") REFERENCES "
                + TravelExpensesContract.TripParticipants.TABLE_NAME + "(" + TravelExpensesContract.TripParticipants._ID + "))");

        database.execSQL("CREATE TABLE " + TravelExpensesContract.CurrencyRates.TABLE_NAME + " ("
                + TravelExpensesContract.CurrencyRates._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.CurrencyRates.COLUMN_BASE_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.CurrencyRates.COLUMN_TARGET_CURRENCY_CODE + " TEXT NOT NULL, "
                + TravelExpensesContract.CurrencyRates.COLUMN_EXCHANGE_RATE + " TEXT NOT NULL, "
                + TravelExpensesContract.CurrencyRates.COLUMN_FETCHED_AT + " INTEGER NOT NULL, "
                + "UNIQUE (" + TravelExpensesContract.CurrencyRates.COLUMN_BASE_CURRENCY_CODE + ", "
                + TravelExpensesContract.CurrencyRates.COLUMN_TARGET_CURRENCY_CODE + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            database.execSQL("ALTER TABLE " + TravelExpensesContract.TripExpenses.TABLE_NAME
                    + " ADD COLUMN " + TravelExpensesContract.TripExpenses.COLUMN_PAYMENT_METHOD_CODE
                    + " TEXT NOT NULL DEFAULT 'CASH'");
        }
        if (oldVersion < 3) {
            createGlobalExpenseCategoriesTable(database);
            database.execSQL("INSERT OR IGNORE INTO " + TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME + " ("
                    + TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + ", "
                    + TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME + ", "
                    + TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION + ") "
                    + "SELECT "
                    + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + ", "
                    + TravelExpensesContract.TripExpenseCategories.COLUMN_NAME + ", "
                    + TravelExpensesContract.TripExpenseCategories.COLUMN_DESCRIPTION + " "
                    + "FROM " + TravelExpensesContract.TripExpenseCategories.TABLE_NAME + " "
                    + "WHERE " + TravelExpensesContract.TripExpenseCategories.COLUMN_CODE + " LIKE 'CUSTOM_%'");
        }
    }

    private void createGlobalExpenseCategoriesTable(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TravelExpensesContract.GlobalExpenseCategories.TABLE_NAME + " ("
                + TravelExpensesContract.GlobalExpenseCategories._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TravelExpensesContract.GlobalExpenseCategories.COLUMN_CODE + " TEXT NOT NULL UNIQUE, "
                + TravelExpensesContract.GlobalExpenseCategories.COLUMN_NAME + " TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + TravelExpensesContract.GlobalExpenseCategories.COLUMN_DESCRIPTION + " TEXT)");
    }
}
