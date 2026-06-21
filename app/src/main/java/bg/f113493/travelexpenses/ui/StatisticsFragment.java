package bg.f113493.travelexpenses.ui;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.R;
import bg.f113493.travelexpenses.data.TravelExpensesRepository;
import bg.f113493.travelexpenses.model.CategorySpendingStatistic;
import bg.f113493.travelexpenses.model.ExpenseCategoryOption;
import bg.f113493.travelexpenses.model.ParticipantCategoryStatistic;
import bg.f113493.travelexpenses.model.TripParticipant;

/**
 * Shows category percentages and participant spending statistics for the selected trip.
 */
public class StatisticsFragment extends Fragment {
    private static final String ARGUMENT_TRIP_ID = "argument_trip_id";
    private static final long ALL_CATEGORIES_ID = -1L;
    private static final long ALL_PARTICIPANTS_ID = -1L;
    private static final String ALL_PAYMENT_METHODS_CODE = "";

    private long tripId;
    private boolean showingPeopleStatistics;
    private boolean showingShareStatistics;
    private TravelExpensesRepository travelExpensesRepository;
    private Spinner categorySpinner;
    private Spinner participantSpinner;
    private Spinner paymentMethodSpinner;
    private TextView categoryLabelTextView;
    private TextView participantLabelTextView;
    private View peopleModeButtonRow;
    private Button showCategoryStatisticsButton;
    private Button showPeopleStatisticsButton;
    private Button showPaidStatisticsButton;
    private Button showShareStatisticsButton;
    private TextView statisticsTotalTextView;
    private ArrayAdapter<String> statisticsListAdapter;
    private final List<Long> categoryIds = new ArrayList<>();
    private final List<Long> participantIds = new ArrayList<>();
    private final List<String> paymentMethodCodes = new ArrayList<>();

    public static StatisticsFragment newInstance(long tripId) {
        StatisticsFragment fragment = new StatisticsFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARGUMENT_TRIP_ID, tripId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getArguments() == null ? -1L : getArguments().getLong(ARGUMENT_TRIP_ID, -1L);
        travelExpensesRepository = new TravelExpensesRepository(getActivity());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (statisticsListAdapter != null) {
            loadFilterOptions();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_statistics, container, false);
        categorySpinner = rootView.findViewById(R.id.statistics_category_spinner);
        participantSpinner = rootView.findViewById(R.id.statistics_participant_spinner);
        paymentMethodSpinner = rootView.findViewById(R.id.statistics_payment_method_spinner);
        categoryLabelTextView = rootView.findViewById(R.id.statistics_category_label_text);
        participantLabelTextView = rootView.findViewById(R.id.statistics_participant_label_text);
        peopleModeButtonRow = rootView.findViewById(R.id.statistics_people_mode_button_row);
        showCategoryStatisticsButton = rootView.findViewById(R.id.show_category_statistics_button);
        showPeopleStatisticsButton = rootView.findViewById(R.id.show_people_statistics_button);
        showPaidStatisticsButton = rootView.findViewById(R.id.show_paid_statistics_button);
        showShareStatisticsButton = rootView.findViewById(R.id.show_share_statistics_button);
        statisticsTotalTextView = rootView.findViewById(R.id.statistics_total_text);
        ListView statisticsResultListView = rootView.findViewById(R.id.statistics_result_list_view);

        statisticsListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, new ArrayList<String>());
        statisticsResultListView.setAdapter(statisticsListAdapter);

        showCategoryStatisticsButton.setOnClickListener(view -> showCategoryStatistics());
        showPeopleStatisticsButton.setOnClickListener(view -> showPeopleStatistics());
        showPaidStatisticsButton.setOnClickListener(view -> showPaidStatistics());
        showShareStatisticsButton.setOnClickListener(view -> showShareStatistics());

        loadFilterOptions();
        return rootView;
    }

    private void showCategoryStatistics() {
        showingPeopleStatistics = false;
        loadStatistics();
    }

    private void showPeopleStatistics() {
        showingPeopleStatistics = true;
        loadStatistics();
    }

    private void showPaidStatistics() {
        showingShareStatistics = false;
        loadStatistics();
    }

    private void showShareStatistics() {
        showingShareStatistics = true;
        loadStatistics();
    }

    private void loadFilterOptions() {
        loadCategoryOptions();
        loadParticipantOptions();
        loadPaymentMethodOptions();
        loadStatistics();
    }

    private void loadCategoryOptions() {
        List<String> categoryLabels = new ArrayList<>();
        categoryIds.clear();
        categoryLabels.add(getString(R.string.statistics_all_categories_text));
        categoryIds.add(ALL_CATEGORIES_ID);

        List<ExpenseCategoryOption> categoryOptions = travelExpensesRepository.getExpenseCategoryOptionsForTrip(tripId);
        for (ExpenseCategoryOption categoryOption : categoryOptions) {
            categoryLabels.add(categoryOption.getDisplayName());
            categoryIds.add(categoryOption.getId());
        }

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, categoryLabels);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadStatistics();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                loadStatistics();
            }
        });
    }

    private void loadParticipantOptions() {
        List<String> participantLabels = new ArrayList<>();
        participantIds.clear();
        participantLabels.add(getString(R.string.statistics_all_participants_text));
        participantIds.add(ALL_PARTICIPANTS_ID);

        List<TripParticipant> participants = travelExpensesRepository.getParticipantsForTrip(tripId);
        for (TripParticipant participant : participants) {
            participantLabels.add(participant.getDisplayName());
            participantIds.add(participant.getId());
        }

        ArrayAdapter<String> participantAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, participantLabels);
        participantAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        participantSpinner.setAdapter(participantAdapter);
        participantSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadStatistics();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                loadStatistics();
            }
        });
    }

    private void loadPaymentMethodOptions() {
        List<String> paymentMethodLabels = new ArrayList<>();
        paymentMethodCodes.clear();
        paymentMethodLabels.add(getString(R.string.statistics_all_payment_methods_text));
        paymentMethodCodes.add(ALL_PAYMENT_METHODS_CODE);

        String[] paymentMethodNamesFromResources = getResources().getStringArray(R.array.payment_method_names);
        String[] paymentMethodCodesFromResources = getResources().getStringArray(R.array.payment_method_codes);
        for (int index = 0; index < paymentMethodCodesFromResources.length; index++) {
            paymentMethodLabels.add(paymentMethodNamesFromResources[index]);
            paymentMethodCodes.add(paymentMethodCodesFromResources[index]);
        }

        ArrayAdapter<String> paymentMethodAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, paymentMethodLabels);
        paymentMethodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        paymentMethodSpinner.setAdapter(paymentMethodAdapter);
        paymentMethodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadStatistics();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                loadStatistics();
            }
        });
    }

    private void loadStatistics() {
        updateVisibleFilters();
        if (showingPeopleStatistics) {
            loadPeopleStatistics();
        } else {
            loadCategoryStatistics();
        }
    }

    private void loadCategoryStatistics() {
        long selectedParticipantId = getSelectedParticipantId();
        String selectedPaymentMethodCode = getSelectedPaymentMethodCode();
        List<CategorySpendingStatistic> statistics = selectedParticipantId == ALL_PARTICIPANTS_ID
                ? travelExpensesRepository.getCategoryStatisticsForTrip(tripId, selectedPaymentMethodCode)
                : travelExpensesRepository.getCategoryShareStatisticsForParticipant(tripId, selectedParticipantId, selectedPaymentMethodCode);

        BigDecimal totalAmount = calculateCategoryTotalAmount(statistics);
        int totalTextResourceId = selectedParticipantId == ALL_PARTICIPANTS_ID
                ? R.string.statistics_category_total_text
                : R.string.statistics_participant_category_total_text;
        statisticsTotalTextView.setText(getString(totalTextResourceId, totalAmount.toPlainString()));

        List<String> statisticLabels = new ArrayList<>();
        for (CategorySpendingStatistic statistic : statistics) {
            statisticLabels.add(statistic.getListLabel());
        }
        updateStatisticsList(statisticLabels);
    }

    private void loadPeopleStatistics() {
        long selectedCategoryId = getSelectedCategoryId();
        String selectedPaymentMethodCode = getSelectedPaymentMethodCode();
        List<ParticipantCategoryStatistic> statistics = showingShareStatistics
                ? travelExpensesRepository.getShareStatisticsForTripCategory(tripId, selectedCategoryId, selectedPaymentMethodCode)
                : travelExpensesRepository.getPaidStatisticsForTripCategory(tripId, selectedCategoryId, selectedPaymentMethodCode);

        BigDecimal totalAmount = calculateParticipantTotalAmount(statistics);
        int totalTextResourceId = showingShareStatistics
                ? R.string.statistics_share_total_text
                : R.string.statistics_paid_total_text;
        statisticsTotalTextView.setText(getString(totalTextResourceId, totalAmount.toPlainString()));

        List<String> statisticLabels = new ArrayList<>();
        for (ParticipantCategoryStatistic statistic : statistics) {
            statisticLabels.add(statistic.getListLabel());
        }
        updateStatisticsList(statisticLabels);
    }

    private void updateStatisticsList(List<String> statisticLabels) {
        if (statisticLabels.isEmpty()) {
            statisticLabels.add(getString(R.string.statistics_empty_text));
        }

        statisticsListAdapter.clear();
        statisticsListAdapter.addAll(statisticLabels);
        statisticsListAdapter.notifyDataSetChanged();
    }

    private long getSelectedCategoryId() {
        int selectedPosition = categorySpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= categoryIds.size()) {
            return ALL_CATEGORIES_ID;
        }

        return categoryIds.get(selectedPosition);
    }

    private long getSelectedParticipantId() {
        int selectedPosition = participantSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= participantIds.size()) {
            return ALL_PARTICIPANTS_ID;
        }

        return participantIds.get(selectedPosition);
    }

    private String getSelectedPaymentMethodCode() {
        int selectedPosition = paymentMethodSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= paymentMethodCodes.size()) {
            return ALL_PAYMENT_METHODS_CODE;
        }

        return paymentMethodCodes.get(selectedPosition);
    }

    private BigDecimal calculateCategoryTotalAmount(List<CategorySpendingStatistic> statistics) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CategorySpendingStatistic statistic : statistics) {
            totalAmount = totalAmount.add(statistic.getAmount());
        }
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateParticipantTotalAmount(List<ParticipantCategoryStatistic> statistics) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ParticipantCategoryStatistic statistic : statistics) {
            totalAmount = totalAmount.add(statistic.getAmount());
        }
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }

    private void updateVisibleFilters() {
        int peopleVisibility = showingPeopleStatistics ? View.VISIBLE : View.GONE;
        int categoryVisibility = showingPeopleStatistics ? View.GONE : View.VISIBLE;

        categoryLabelTextView.setVisibility(peopleVisibility);
        categorySpinner.setVisibility(peopleVisibility);
        peopleModeButtonRow.setVisibility(peopleVisibility);
        participantLabelTextView.setVisibility(categoryVisibility);
        participantSpinner.setVisibility(categoryVisibility);

        showCategoryStatisticsButton.setEnabled(showingPeopleStatistics);
        showPeopleStatisticsButton.setEnabled(!showingPeopleStatistics);
        showPaidStatisticsButton.setEnabled(showingShareStatistics);
        showShareStatisticsButton.setEnabled(!showingShareStatistics);
    }
}
