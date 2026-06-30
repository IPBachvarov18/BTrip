package bg.f113493.travelexpenses.ui;

import android.app.AlertDialog;
import android.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.CreateExpenseActivity;
import bg.f113493.travelexpenses.R;
import bg.f113493.travelexpenses.TripDetailsActivity;
import bg.f113493.travelexpenses.data.ExpenseRepository;
import bg.f113493.travelexpenses.model.TripExpense;
import bg.f113493.travelexpenses.service.ExpenseService;

/**
 * Shows expenses for the selected trip and supports create, update and delete actions.
 */
public class ExpensesFragment extends Fragment {
    private static final String ARGUMENT_TRIP_ID = "argument_trip_id";

    private long tripId;
    private ExpenseRepository expenseRepository;
    private ExpenseService expenseService;
    private ArrayAdapter<String> expenseListAdapter;
    private final List<TripExpense> displayedExpenses = new ArrayList<>();

    public static ExpensesFragment newInstance(long tripId) {
        ExpensesFragment fragment = new ExpensesFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARGUMENT_TRIP_ID, tripId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getArguments() == null ? -1L : getArguments().getLong(ARGUMENT_TRIP_ID, -1L);
        expenseRepository = new ExpenseRepository(getActivity());
        expenseService = new ExpenseService(getActivity());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (expenseListAdapter != null) {
            loadExpenses();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_expenses, container, false);
        ListView expenseSummaryListView = rootView.findViewById(R.id.expense_summary_list_view);
        Button addExpenseButton = rootView.findViewById(R.id.add_expense_button);

        expenseListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, new ArrayList<String>());
        expenseSummaryListView.setAdapter(expenseListAdapter);
        expenseSummaryListView.setOnItemClickListener((parent, view, position, id) -> openEditExpenseScreen(position));
        expenseSummaryListView.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteExpenseConfirmation(position);
            return true;
        });
        addExpenseButton.setOnClickListener(view -> openCreateExpenseScreen());

        loadExpenses();
        return rootView;
    }

    private void loadExpenses() {
        displayedExpenses.clear();
        displayedExpenses.addAll(expenseRepository.getExpensesForTrip(tripId));

        List<String> expenseLabels = new ArrayList<>();
        for (TripExpense expense : displayedExpenses) {
            expenseLabels.add(expense.getListLabel());
        }
        if (expenseLabels.isEmpty()) {
            expenseLabels.add(getString(R.string.expense_list_empty_action_text));
        }

        expenseListAdapter.clear();
        expenseListAdapter.addAll(expenseLabels);
        expenseListAdapter.notifyDataSetChanged();
    }

    private void openCreateExpenseScreen() {
        Intent createExpenseIntent = new Intent(getActivity(), CreateExpenseActivity.class);
        createExpenseIntent.putExtra(CreateExpenseActivity.EXTRA_TRIP_ID, tripId);
        startActivity(createExpenseIntent);
    }

    private void openEditExpenseScreen(int position) {
        if (position >= displayedExpenses.size()) {
            return;
        }

        TripExpense selectedExpense = displayedExpenses.get(position);
        Intent editExpenseIntent = new Intent(getActivity(), CreateExpenseActivity.class);
        editExpenseIntent.putExtra(CreateExpenseActivity.EXTRA_TRIP_ID, tripId);
        editExpenseIntent.putExtra(CreateExpenseActivity.EXTRA_EXPENSE_ID, selectedExpense.getId());
        startActivity(editExpenseIntent);
    }

    private void showDeleteExpenseConfirmation(int position) {
        if (position >= displayedExpenses.size()) {
            return;
        }

        TripExpense selectedExpense = displayedExpenses.get(position);
        new AlertDialog.Builder(getActivity())
                .setTitle(R.string.delete_expense_dialog_title)
                .setMessage(R.string.delete_expense_dialog_message)
                .setPositiveButton(R.string.delete_expense_confirm_button_text, (dialog, which) -> deleteExpense(selectedExpense))
                .setNegativeButton(R.string.cancel_button_text, null)
                .show();
    }

    private void deleteExpense(TripExpense expense) {
        expenseService.deleteExpense(expense.getId());
        Toast.makeText(getActivity(), R.string.expense_deleted_message, Toast.LENGTH_SHORT).show();
        loadExpenses();
        if (getActivity() instanceof TripDetailsActivity) {
            ((TripDetailsActivity) getActivity()).refreshTripOverview();
        }
    }
}
