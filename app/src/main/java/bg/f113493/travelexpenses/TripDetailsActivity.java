package bg.f113493.travelexpenses;

import android.app.Activity;
import android.app.Fragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import bg.f113493.travelexpenses.data.CurrencyRateRepository;
import bg.f113493.travelexpenses.data.ExpenseRepository;
import bg.f113493.travelexpenses.data.ParticipantRepository;
import bg.f113493.travelexpenses.data.TripRepository;
import bg.f113493.travelexpenses.model.CurrencyRate;
import bg.f113493.travelexpenses.model.Trip;
import bg.f113493.travelexpenses.model.TripExpense;
import bg.f113493.travelexpenses.service.DebtService;
import bg.f113493.travelexpenses.service.ExchangeRateSyncService;
import bg.f113493.travelexpenses.ui.DebtsFragment;
import bg.f113493.travelexpenses.ui.ExpensesFragment;
import bg.f113493.travelexpenses.ui.ParticipantsFragment;
import bg.f113493.travelexpenses.ui.StatisticsFragment;

/**
 * Displays one trip and hosts fragments for expenses, participants, debts and statistics.
 */
public class TripDetailsActivity extends Activity {
    public static final String EXTRA_TRIP_ID = "bg.f113493.travelexpenses.EXTRA_TRIP_ID";

    private long currentTripId;
    private TripRepository tripRepository;
    private ParticipantRepository participantRepository;
    private ExpenseRepository expenseRepository;
    private CurrencyRateRepository currencyRateRepository;
    private DebtService debtService;
    private TextView tripDetailsTitleTextView;
    private TextView tripParticipantCountTextView;
    private TextView tripSummaryTextView;
    private TextView exchangeRateStatusTextView;
    private boolean exchangeRateReceiverRegistered;

    private final BroadcastReceiver exchangeRateBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean successful = intent.getBooleanExtra(ExchangeRateSyncService.EXTRA_SYNC_SUCCESSFUL, false);
            if (successful) {
                String exchangeRate = intent.getStringExtra(ExchangeRateSyncService.EXTRA_EXCHANGE_RATE);
                exchangeRateStatusTextView.setText(getString(R.string.exchange_rate_loaded_text, exchangeRate));
            } else {
                String errorMessage = intent.getStringExtra(ExchangeRateSyncService.EXTRA_ERROR_MESSAGE);
                exchangeRateStatusTextView.setText(getString(R.string.exchange_rate_error_text, errorMessage));
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        currentTripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1L);
        if (currentTripId == -1L) {
            finish();
            return;
        }

        tripRepository = new TripRepository(this);
        participantRepository = new ParticipantRepository(this);
        expenseRepository = new ExpenseRepository(this);
        currencyRateRepository = new CurrencyRateRepository(this);
        debtService = new DebtService(this);
        tripDetailsTitleTextView = findViewById(R.id.trip_details_title_text);
        tripParticipantCountTextView = findViewById(R.id.trip_participant_count_text);
        tripSummaryTextView = findViewById(R.id.trip_summary_text);
        exchangeRateStatusTextView = findViewById(R.id.exchange_rate_status_text);

        Button backButton = findViewById(R.id.trip_details_back_button);
        backButton.setOnClickListener(view -> finish());

        setupFragmentButtons();
        displayTripHeader();
        displayStoredExchangeRate();

        if (savedInstanceState == null) {
            showExpensesFragment();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayTripHeader();
    }

    public void refreshTripOverview() {
        displayTripHeader();
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerExchangeRateReceiver();
        startExchangeRateSyncService();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (exchangeRateReceiverRegistered) {
            unregisterReceiver(exchangeRateBroadcastReceiver);
            exchangeRateReceiverRegistered = false;
        }
    }

    private void setupFragmentButtons() {
        Button showExpensesFragmentButton = findViewById(R.id.show_expenses_fragment_button);
        Button showParticipantsFragmentButton = findViewById(R.id.show_participants_fragment_button);
        Button showDebtsFragmentButton = findViewById(R.id.show_debts_fragment_button);
        Button showStatisticsFragmentButton = findViewById(R.id.show_statistics_fragment_button);

        showExpensesFragmentButton.setOnClickListener(view -> showExpensesFragment());
        showParticipantsFragmentButton.setOnClickListener(view -> showParticipantsFragment());
        showDebtsFragmentButton.setOnClickListener(view -> showDebtsFragment());
        showStatisticsFragmentButton.setOnClickListener(view -> showStatisticsFragment());
    }

    private void displayTripHeader() {
        Trip trip = tripRepository.getTripById(currentTripId);
        if (trip == null) {
            tripDetailsTitleTextView.setText(R.string.unknown_trip_title);
            return;
        }

        tripDetailsTitleTextView.setText(trip.getTitle() + " · " + trip.getDestination());
        int participantCount = participantRepository.getParticipantCountForTrip(currentTripId);
        tripParticipantCountTextView.setText(getString(R.string.trip_participant_count_text, participantCount));
        displayTripSummary();
    }

    private void displayTripSummary() {
        List<TripExpense> tripExpenses = expenseRepository.getExpensesForTrip(currentTripId);
        BigDecimal totalExpenseAmount = BigDecimal.ZERO;
        for (TripExpense tripExpense : tripExpenses) {
            totalExpenseAmount = totalExpenseAmount.add(tripExpense.getPayerAmount());
        }

        BigDecimal openDebtTotal = debtService.getOpenDebtTotalForTrip(currentTripId);
        tripSummaryTextView.setText(getString(
                R.string.trip_summary_text,
                totalExpenseAmount.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                tripExpenses.size(),
                openDebtTotal.setScale(2, RoundingMode.HALF_UP).toPlainString()
        ));
    }

    private void displayStoredExchangeRate() {
        CurrencyRate storedCurrencyRate = currencyRateRepository.getLatestCurrencyRate("EUR", "USD");
        if (storedCurrencyRate == null) {
            exchangeRateStatusTextView.setText(R.string.exchange_rate_unavailable_text);
            return;
        }

        exchangeRateStatusTextView.setText(getString(
                R.string.exchange_rate_saved_text,
                storedCurrencyRate.getExchangeRate().toPlainString()
        ));
    }

    private void registerExchangeRateReceiver() {
        IntentFilter exchangeRateFilter = new IntentFilter(ExchangeRateSyncService.ACTION_EXCHANGE_RATE_UPDATED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(exchangeRateBroadcastReceiver, exchangeRateFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(exchangeRateBroadcastReceiver, exchangeRateFilter);
        }
        exchangeRateReceiverRegistered = true;
    }

    private void startExchangeRateSyncService() {
        exchangeRateStatusTextView.setText(R.string.exchange_rate_loading_text);
        Intent exchangeRateServiceIntent = new Intent(this, ExchangeRateSyncService.class);
        startService(exchangeRateServiceIntent);
    }

    private void showExpensesFragment() {
        showFragment(ExpensesFragment.newInstance(currentTripId));
    }

    private void showParticipantsFragment() {
        showFragment(ParticipantsFragment.newInstance(currentTripId));
    }

    private void showDebtsFragment() {
        showFragment(DebtsFragment.newInstance(currentTripId));
    }

    private void showStatisticsFragment() {
        showFragment(StatisticsFragment.newInstance(currentTripId));
    }

    private void showFragment(Fragment fragment) {
        getFragmentManager()
                .beginTransaction()
                .replace(R.id.trip_details_fragment_container, fragment)
                .commit();
    }
}
