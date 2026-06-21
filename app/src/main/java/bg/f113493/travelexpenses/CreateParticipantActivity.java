package bg.f113493.travelexpenses;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import bg.f113493.travelexpenses.data.TravelExpensesRepository;

/**
 * Collects participant data and stores it for the selected trip.
 */
public class CreateParticipantActivity extends Activity {
    public static final String EXTRA_TRIP_ID = "bg.f113493.travelexpenses.EXTRA_TRIP_ID";

    private long tripId;
    private TravelExpensesRepository travelExpensesRepository;
    private EditText participantDisplayNameInput;
    private Spinner participantCurrencySpinner;
    private CheckBox guestParticipantCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_participant);

        tripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1L);
        if (tripId == -1L) {
            finish();
            return;
        }

        travelExpensesRepository = new TravelExpensesRepository(this);
        participantDisplayNameInput = findViewById(R.id.participant_display_name_input);
        participantCurrencySpinner = findViewById(R.id.participant_currency_spinner);
        guestParticipantCheckBox = findViewById(R.id.guest_participant_checkbox);

        setupCurrencySpinner();

        Button backButton = findViewById(R.id.create_participant_back_button);
        backButton.setOnClickListener(view -> finish());

        Button saveParticipantButton = findViewById(R.id.save_participant_button);
        saveParticipantButton.setOnClickListener(view -> saveParticipantIfFormIsValid());
    }

    private void setupCurrencySpinner() {
        ArrayAdapter<CharSequence> currencyAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.supported_currency_codes,
                android.R.layout.simple_spinner_item
        );
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        participantCurrencySpinner.setAdapter(currencyAdapter);
    }

    private void saveParticipantIfFormIsValid() {
        String displayName = participantDisplayNameInput.getText().toString().trim();
        if (displayName.isEmpty()) {
            participantDisplayNameInput.setError(getString(R.string.participant_display_name_required_error));
            participantDisplayNameInput.requestFocus();
            return;
        }

        String preferredCurrencyCode = participantCurrencySpinner.getSelectedItem().toString();
        boolean guestParticipant = guestParticipantCheckBox.isChecked();
        travelExpensesRepository.createTripParticipant(
                tripId,
                displayName,
                preferredCurrencyCode,
                guestParticipant
        );

        Toast.makeText(this, R.string.participant_created_message, Toast.LENGTH_SHORT).show();
        finish();
    }
}
