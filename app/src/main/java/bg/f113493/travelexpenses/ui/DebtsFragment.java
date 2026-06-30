package bg.f113493.travelexpenses.ui;

import android.app.AlertDialog;
import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.R;
import bg.f113493.travelexpenses.TripDetailsActivity;
import bg.f113493.travelexpenses.data.DebtRepository;
import bg.f113493.travelexpenses.model.ExpenseAllocation;
import bg.f113493.travelexpenses.service.DebtService;

/**
 * Shows open and settled debts for the selected trip.
 */
public class DebtsFragment extends Fragment {
    private static final String ARGUMENT_TRIP_ID = "argument_trip_id";

    private long tripId;
    private boolean showingSettledDebts;
    private DebtRepository debtRepository;
    private DebtService debtService;
    private ArrayAdapter<String> debtListAdapter;
    private TextView openDebtTotalTextView;
    private Button showOpenDebtsButton;
    private Button showSettledDebtsButton;
    private final List<ExpenseAllocation> displayedDebtAllocations = new ArrayList<>();

    public static DebtsFragment newInstance(long tripId) {
        DebtsFragment fragment = new DebtsFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARGUMENT_TRIP_ID, tripId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getArguments() == null ? -1L : getArguments().getLong(ARGUMENT_TRIP_ID, -1L);
        debtRepository = new DebtRepository(getActivity());
        debtService = new DebtService(getActivity());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (debtListAdapter != null) {
            loadDebtData();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_debts, container, false);
        openDebtTotalTextView = rootView.findViewById(R.id.open_debt_total_text);
        showOpenDebtsButton = rootView.findViewById(R.id.show_open_debts_button);
        showSettledDebtsButton = rootView.findViewById(R.id.show_settled_debts_button);
        ListView debtSummaryListView = rootView.findViewById(R.id.debt_summary_list_view);

        debtListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, new ArrayList<String>());
        debtSummaryListView.setAdapter(debtListAdapter);
        debtSummaryListView.setOnItemClickListener((parent, view, position, id) -> handleDebtClick(position));
        showOpenDebtsButton.setOnClickListener(view -> showOpenDebts());
        showSettledDebtsButton.setOnClickListener(view -> showSettledDebts());

        loadDebtData();
        return rootView;
    }

    private void showOpenDebts() {
        showingSettledDebts = false;
        loadDebtData();
    }

    private void showSettledDebts() {
        showingSettledDebts = true;
        loadDebtData();
    }

    private void handleDebtClick(int position) {
        if (showingSettledDebts || position >= displayedDebtAllocations.size()) {
            return;
        }

        ExpenseAllocation selectedAllocation = displayedDebtAllocations.get(position);
        showSettleDebtConfirmation(selectedAllocation);
    }

    private void showSettleDebtConfirmation(ExpenseAllocation selectedAllocation) {
        new AlertDialog.Builder(getActivity())
                .setTitle(R.string.settle_debt_dialog_title)
                .setMessage(R.string.settle_debt_dialog_message)
                .setPositiveButton(R.string.settle_debt_confirm_button_text, (dialog, which) -> settleDebt(selectedAllocation))
                .setNegativeButton(R.string.cancel_button_text, null)
                .show();
    }

    private void settleDebt(ExpenseAllocation selectedAllocation) {
        debtService.markAllocationAsSettled(selectedAllocation.getId());
        Toast.makeText(getActivity(), R.string.allocation_settled_message, Toast.LENGTH_SHORT).show();
        loadDebtData();
        if (getActivity() instanceof TripDetailsActivity) {
            ((TripDetailsActivity) getActivity()).refreshTripOverview();
        }
    }

    private void loadDebtData() {
        updateOpenDebtTotal();
        updateFilterButtons();
        displayedDebtAllocations.clear();
        displayedDebtAllocations.addAll(debtRepository.getDebtAllocationsForTrip(tripId, showingSettledDebts));

        List<String> debtLabels = new ArrayList<>();
        for (ExpenseAllocation allocation : displayedDebtAllocations) {
            debtLabels.add(allocation.getListLabel());
        }

        if (debtLabels.isEmpty()) {
            int emptyMessageResourceId = showingSettledDebts
                    ? R.string.settled_debt_empty_text
                    : R.string.open_debt_empty_text;
            debtLabels.add(getString(emptyMessageResourceId));
        }

        debtListAdapter.clear();
        debtListAdapter.addAll(debtLabels);
        debtListAdapter.notifyDataSetChanged();
    }

    private void updateOpenDebtTotal() {
        BigDecimal openDebtTotal = debtService.getOpenDebtTotalForTrip(tripId);
        openDebtTotalTextView.setText(getString(R.string.open_debt_total_text, openDebtTotal.toPlainString()));
    }

    private void updateFilterButtons() {
        showOpenDebtsButton.setEnabled(showingSettledDebts);
        showSettledDebtsButton.setEnabled(!showingSettledDebts);
    }
}
