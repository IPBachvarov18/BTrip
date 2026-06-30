package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.TripParticipant;

/**
 * Handles SQLite operations related to trip participants.
 */
public class ParticipantRepository extends BaseTravelExpensesRepository {

    public ParticipantRepository(Context context) {
        super(context);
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

    private TripParticipant readParticipantFromCursor(Cursor cursor) {
        return new TripParticipant(
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants._ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_TRIP_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_DISPLAY_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_PREFERRED_CURRENCY_CODE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(TravelExpensesContract.TripParticipants.COLUMN_IS_GUEST)) == 1
        );
    }
}
