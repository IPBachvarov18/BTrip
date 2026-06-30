package bg.f113493.travelexpenses.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.model.Trip;

/**
 * Handles SQLite operations related to trips.
 */
public class TripRepository extends BaseTravelExpensesRepository {

    public TripRepository(Context context) {
        super(context);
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
}
