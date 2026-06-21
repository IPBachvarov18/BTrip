package bg.f113493.travelexpenses.data;

import android.provider.BaseColumns;

/**
 * Centralizes SQLite table and column names so database queries stay consistent.
 */
public final class TravelExpensesContract {
    private TravelExpensesContract() {
    }

    public static final class Trips implements BaseColumns {
        public static final String TABLE_NAME = "trips";
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_DESTINATION = "destination";
        public static final String COLUMN_START_DATE = "start_date";
        public static final String COLUMN_END_DATE = "end_date";
        public static final String COLUMN_DESCRIPTION = "description";

        private Trips() {
        }
    }

    public static final class TripParticipants implements BaseColumns {
        public static final String TABLE_NAME = "trip_participants";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_DISPLAY_NAME = "display_name";
        public static final String COLUMN_PREFERRED_CURRENCY_CODE = "preferred_currency_code";
        public static final String COLUMN_IS_GUEST = "is_guest";

        private TripParticipants() {
        }
    }

    public static final class TripExpenseCategories implements BaseColumns {
        public static final String TABLE_NAME = "trip_expense_categories";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_CODE = "code";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DESCRIPTION = "description";

        private TripExpenseCategories() {
        }
    }

    public static final class GlobalExpenseCategories implements BaseColumns {
        public static final String TABLE_NAME = "global_expense_categories";
        public static final String COLUMN_CODE = "code";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DESCRIPTION = "description";

        private GlobalExpenseCategories() {
        }
    }

    public static final class TripExpenses implements BaseColumns {
        public static final String TABLE_NAME = "trip_expenses";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_PAYER_PARTICIPANT_ID = "payer_participant_id";
        public static final String COLUMN_CATEGORY_ID = "category_id";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_ORIGINAL_AMOUNT = "original_amount";
        public static final String COLUMN_ORIGINAL_CURRENCY_CODE = "original_currency_code";
        public static final String COLUMN_PAYMENT_METHOD_CODE = "payment_method_code";
        public static final String COLUMN_PAYER_AMOUNT = "payer_amount";
        public static final String COLUMN_PAYER_CURRENCY_CODE = "payer_currency_code";
        public static final String COLUMN_EXCHANGE_RATE_TO_PAYER_CURRENCY = "exchange_rate_to_payer_currency";
        public static final String COLUMN_CREATED_AT = "created_at";

        private TripExpenses() {
        }
    }

    public static final class ExpenseAllocations implements BaseColumns {
        public static final String TABLE_NAME = "expense_allocations";
        public static final String COLUMN_EXPENSE_ID = "expense_id";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_DEBTOR_PARTICIPANT_ID = "debtor_participant_id";
        public static final String COLUMN_AMOUNT = "amount";
        public static final String COLUMN_CURRENCY_CODE = "currency_code";
        public static final String COLUMN_IS_SETTLED = "is_settled";
        public static final String COLUMN_SETTLED_AT = "settled_at";
        public static final String COLUMN_SETTLED_NOTE = "settled_note";

        private ExpenseAllocations() {
        }
    }

    public static final class CurrencyRates implements BaseColumns {
        public static final String TABLE_NAME = "currency_rates";
        public static final String COLUMN_BASE_CURRENCY_CODE = "base_currency_code";
        public static final String COLUMN_TARGET_CURRENCY_CODE = "target_currency_code";
        public static final String COLUMN_EXCHANGE_RATE = "exchange_rate";
        public static final String COLUMN_FETCHED_AT = "fetched_at";

        private CurrencyRates() {
        }
    }
}
