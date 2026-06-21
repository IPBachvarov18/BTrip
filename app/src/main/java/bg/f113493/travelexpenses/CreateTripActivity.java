package bg.f113493.travelexpenses;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Locale;

import bg.f113493.travelexpenses.data.TravelExpensesRepository;

/**
 * Collects trip data from the user and stores a new trip in SQLite.
 */
public class CreateTripActivity extends Activity {
    private TravelExpensesRepository travelExpensesRepository;
    private EditText tripTitleInput;
    private EditText tripDestinationInput;
    private EditText tripStartDateInput;
    private EditText tripEndDateInput;
    private EditText tripDescriptionInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_trip);

        travelExpensesRepository = new TravelExpensesRepository(this);
        tripTitleInput = findViewById(R.id.trip_title_input);
        tripDestinationInput = findViewById(R.id.trip_destination_input);
        tripStartDateInput = findViewById(R.id.trip_start_date_input);
        tripEndDateInput = findViewById(R.id.trip_end_date_input);
        tripDescriptionInput = findViewById(R.id.trip_description_input);

        setupDatePickerInput(tripStartDateInput);
        setupDatePickerInput(tripEndDateInput);

        Button backButton = findViewById(R.id.create_trip_back_button);
        backButton.setOnClickListener(view -> finish());

        Button saveTripButton = findViewById(R.id.save_trip_button);
        saveTripButton.setOnClickListener(view -> saveTripIfFormIsValid());
    }

    private void setupDatePickerInput(EditText dateInput) {
        dateInput.setOnClickListener(view -> showDatePicker(dateInput));
    }

    private void showDatePicker(EditText dateInput) {
        Calendar selectedDate = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (datePicker, year, month, dayOfMonth) ->
                        dateInput.setText(formatDateForDatabase(year, month, dayOfMonth)),
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private String formatDateForDatabase(int year, int zeroBasedMonth, int dayOfMonth) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, zeroBasedMonth + 1, dayOfMonth);
    }

    private void saveTripIfFormIsValid() {
        String tripTitle = readTrimmedInput(tripTitleInput);
        String tripDestination = readTrimmedInput(tripDestinationInput);
        String tripStartDate = readTrimmedInput(tripStartDateInput);
        String tripEndDate = readTrimmedInput(tripEndDateInput);
        String tripDescription = readTrimmedInput(tripDescriptionInput);

        if (!validateRequiredInput(tripTitleInput, tripTitle, R.string.trip_title_required_error)) {
            return;
        }
        if (!validateRequiredInput(tripDestinationInput, tripDestination, R.string.trip_destination_required_error)) {
            return;
        }
        if (!validateRequiredInput(tripStartDateInput, tripStartDate, R.string.trip_start_date_required_error)) {
            return;
        }
        if (!validateRequiredInput(tripEndDateInput, tripEndDate, R.string.trip_end_date_required_error)) {
            return;
        }
        if (!validateDateOrder(tripStartDate, tripEndDate)) {
            return;
        }

        long createdTripId = travelExpensesRepository.createTrip(
                tripTitle,
                tripDestination,
                tripStartDate,
                tripEndDate,
                tripDescription
        );

        Toast.makeText(this, R.string.trip_created_message, Toast.LENGTH_SHORT).show();
        openTripDetailsScreen(createdTripId);
        finish();
    }

    private String readTrimmedInput(EditText inputField) {
        return inputField.getText().toString().trim();
    }

    private boolean validateRequiredInput(EditText inputField, String inputValue, int errorMessageResourceId) {
        if (!inputValue.isEmpty()) {
            return true;
        }

        inputField.setError(getString(errorMessageResourceId));
        inputField.requestFocus();
        return false;
    }

    private boolean validateDateOrder(String startDate, String endDate) {
        if (endDate.compareTo(startDate) >= 0) {
            return true;
        }

        tripEndDateInput.setError(getString(R.string.trip_date_order_error));
        tripEndDateInput.requestFocus();
        return false;
    }

    private void openTripDetailsScreen(long tripId) {
        Intent tripDetailsIntent = new Intent(this, TripDetailsActivity.class);
        tripDetailsIntent.putExtra(TripDetailsActivity.EXTRA_TRIP_ID, tripId);
        startActivity(tripDetailsIntent);
    }
}
