package bg.f113493.travelexpenses;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.data.ExpenseCategoryRepository;
import bg.f113493.travelexpenses.data.ExpenseRepository;
import bg.f113493.travelexpenses.data.ParticipantRepository;
import bg.f113493.travelexpenses.model.ExpenseCategoryOption;
import bg.f113493.travelexpenses.model.TripExpense;
import bg.f113493.travelexpenses.model.TripParticipant;
import bg.f113493.travelexpenses.service.ExpenseCategoryService;
import bg.f113493.travelexpenses.service.ExpenseService;

/**
 * Collects expense data and creates or updates selected debt allocations in EUR.
 */
public class CreateExpenseActivity extends Activity {
    public static final String EXTRA_TRIP_ID = "bg.f113493.travelexpenses.EXTRA_TRIP_ID";
    public static final String EXTRA_EXPENSE_ID = "bg.f113493.travelexpenses.EXTRA_EXPENSE_ID";

    private static final long NEW_EXPENSE_ID = -1L;

    private long tripId;
    private long editingExpenseId;
    private ParticipantRepository participantRepository;
    private ExpenseRepository expenseRepository;
    private ExpenseCategoryRepository expenseCategoryRepository;
    private ExpenseService expenseService;
    private ExpenseCategoryService expenseCategoryService;
    private List<TripParticipant> tripParticipants = new ArrayList<>();

    private TextView expenseScreenTitleTextView;
    private TextView expenseScreenSubtitleTextView;
    private Spinner expensePayerSpinner;
    private Spinner expenseCategorySpinner;
    private Spinner expenseCurrencySpinner;
    private Spinner expensePaymentMethodSpinner;
    private EditText customExpenseCategoryInput;
    private EditText expenseDescriptionInput;
    private EditText expenseAmountInput;
    private EditText exchangeRateToEuroInput;
    private LinearLayout sharedParticipantCheckboxContainer;
    private TextView sharedParticipantEmptyText;
    private Button addCustomExpenseCategoryButton;
    private Button updateCustomExpenseCategoryButton;
    private Button deleteCustomExpenseCategoryButton;
    private Button saveExpenseButton;
    private final List<ExpenseCategoryOption> expenseCategoryOptions = new ArrayList<>();
    private final List<String> editableGlobalCategoryCodes = new ArrayList<>();
    private final List<CheckBox> sharedParticipantCheckBoxes = new ArrayList<>();
    private final List<Long> selectedSharedParticipantIdsForEditing = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_expense);

        tripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1L);
        editingExpenseId = getIntent().getLongExtra(EXTRA_EXPENSE_ID, NEW_EXPENSE_ID);
        if (tripId == -1L) {
            finish();
            return;
        }

        participantRepository = new ParticipantRepository(this);
        expenseRepository = new ExpenseRepository(this);
        expenseCategoryRepository = new ExpenseCategoryRepository(this);
        expenseService = new ExpenseService(this);
        expenseCategoryService = new ExpenseCategoryService(this);
        TripExpense editingExpense = loadEditingExpenseIfNeeded();
        if (isEditingExistingExpense() && editingExpense == null) {
            finish();
            return;
        }

        bindViews();
        setupPayerSpinner();
        setupCategorySpinner();
        setupCurrencySpinner();
        setupPaymentMethodSpinner();
        setupNavigationButtons();

        if (isEditingExistingExpense()) {
            populateExpenseForm(editingExpense);
        }
    }

    private TripExpense loadEditingExpenseIfNeeded() {
        if (!isEditingExistingExpense()) {
            return null;
        }

        TripExpense editingExpense = expenseRepository.getExpenseById(editingExpenseId);
        if (editingExpense == null || editingExpense.getTripId() != tripId) {
            return null;
        }

        selectedSharedParticipantIdsForEditing.clear();
        selectedSharedParticipantIdsForEditing.addAll(expenseRepository.getSharedParticipantIdsForExpense(editingExpenseId));
        return editingExpense;
    }

    private void bindViews() {
        expenseScreenTitleTextView = findViewById(R.id.create_expense_title_text);
        expenseScreenSubtitleTextView = findViewById(R.id.create_expense_subtitle_text);
        expensePayerSpinner = findViewById(R.id.expense_payer_spinner);
        expenseCategorySpinner = findViewById(R.id.expense_category_spinner);
        expenseCurrencySpinner = findViewById(R.id.expense_currency_spinner);
        expensePaymentMethodSpinner = findViewById(R.id.expense_payment_method_spinner);
        customExpenseCategoryInput = findViewById(R.id.custom_expense_category_input);
        expenseDescriptionInput = findViewById(R.id.expense_description_input);
        expenseAmountInput = findViewById(R.id.expense_amount_input);
        exchangeRateToEuroInput = findViewById(R.id.exchange_rate_to_euro_input);
        sharedParticipantCheckboxContainer = findViewById(R.id.shared_participant_checkbox_container);
        sharedParticipantEmptyText = findViewById(R.id.shared_participant_empty_text);
        addCustomExpenseCategoryButton = findViewById(R.id.add_custom_expense_category_button);
        updateCustomExpenseCategoryButton = findViewById(R.id.update_custom_expense_category_button);
        deleteCustomExpenseCategoryButton = findViewById(R.id.delete_custom_expense_category_button);
        saveExpenseButton = findViewById(R.id.save_expense_button);
    }

    private void setupNavigationButtons() {
        Button backButton = findViewById(R.id.create_expense_back_button);
        backButton.setOnClickListener(view -> finish());
        addCustomExpenseCategoryButton.setOnClickListener(view -> addCustomExpenseCategoryIfValid());
        updateCustomExpenseCategoryButton.setOnClickListener(view -> updateCustomExpenseCategoryIfValid());
        deleteCustomExpenseCategoryButton.setOnClickListener(view -> showDeleteCustomExpenseCategoryConfirmation());
        saveExpenseButton.setOnClickListener(view -> saveExpenseIfFormIsValid());
    }

    private void setupPayerSpinner() {
        tripParticipants = participantRepository.getParticipantsForTrip(tripId);
        if (tripParticipants.isEmpty()) {
            Toast.makeText(this, R.string.expense_requires_participant_message, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        List<String> payerLabels = new ArrayList<>();
        for (TripParticipant participant : tripParticipants) {
            payerLabels.add(participant.getDisplayName());
        }

        ArrayAdapter<String> payerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, payerLabels);
        payerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expensePayerSpinner.setAdapter(payerAdapter);
        expensePayerSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshSharedParticipantCheckboxes();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                refreshSharedParticipantCheckboxes();
            }
        });
        refreshSharedParticipantCheckboxes();
    }

    private void refreshSharedParticipantCheckboxes() {
        sharedParticipantCheckboxContainer.removeAllViews();
        sharedParticipantCheckBoxes.clear();

        int payerPosition = expensePayerSpinner.getSelectedItemPosition();
        if (payerPosition < 0 || payerPosition >= tripParticipants.size()) {
            sharedParticipantCheckboxContainer.setVisibility(View.GONE);
            sharedParticipantEmptyText.setVisibility(View.VISIBLE);
            return;
        }

        long payerParticipantId = tripParticipants.get(payerPosition).getId();
        for (TripParticipant participant : tripParticipants) {
            if (participant.getId() == payerParticipantId) {
                continue;
            }

            CheckBox participantCheckBox = new CheckBox(this);
            participantCheckBox.setText(participant.getDisplayName());
            participantCheckBox.setTextColor(getColor(R.color.app_text_primary));
            participantCheckBox.setTag(participant.getId());
            participantCheckBox.setChecked(selectedSharedParticipantIdsForEditing.contains(participant.getId()));
            sharedParticipantCheckboxContainer.addView(participantCheckBox);
            sharedParticipantCheckBoxes.add(participantCheckBox);
        }

        boolean hasSharedParticipantOptions = !sharedParticipantCheckBoxes.isEmpty();
        sharedParticipantCheckboxContainer.setVisibility(hasSharedParticipantOptions ? View.VISIBLE : View.GONE);
        sharedParticipantEmptyText.setVisibility(hasSharedParticipantOptions ? View.GONE : View.VISIBLE);
    }

    private void setupCategorySpinner() {
        loadExpenseCategoryOptions();
    }

    private void loadExpenseCategoryOptions() {
        expenseCategoryOptions.clear();
        editableGlobalCategoryCodes.clear();
        List<String> categoryLabels = new ArrayList<>();
        String[] defaultCategoryNames = getResources().getStringArray(R.array.expense_category_names);
        String[] defaultCategoryCodes = getResources().getStringArray(R.array.expense_category_codes);

        for (int index = 0; index < defaultCategoryCodes.length; index++) {
            ExpenseCategoryOption defaultCategory = new ExpenseCategoryOption(
                    -1L,
                    defaultCategoryCodes[index],
                    defaultCategoryNames[index]
            );
            expenseCategoryOptions.add(defaultCategory);
            categoryLabels.add(defaultCategory.getDisplayName());
        }

        List<ExpenseCategoryOption> globalCategoryOptions = expenseCategoryRepository.getGlobalExpenseCategoryOptions();
        for (ExpenseCategoryOption globalCategoryOption : globalCategoryOptions) {
            editableGlobalCategoryCodes.add(globalCategoryOption.getCode());
            if (!hasCategoryCode(globalCategoryOption.getCode())) {
                expenseCategoryOptions.add(globalCategoryOption);
                categoryLabels.add(globalCategoryOption.getDisplayName());
            }
        }

        List<ExpenseCategoryOption> savedCategoryOptions = expenseCategoryRepository.getExpenseCategoryOptionsForTrip(tripId);
        for (ExpenseCategoryOption savedCategoryOption : savedCategoryOptions) {
            if (!hasCategoryCode(savedCategoryOption.getCode())) {
                expenseCategoryOptions.add(savedCategoryOption);
                categoryLabels.add(savedCategoryOption.getDisplayName());
            }
        }

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categoryLabels
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expenseCategorySpinner.setAdapter(categoryAdapter);
        expenseCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateCustomCategoryActionButtons();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updateCustomCategoryActionButtons();
            }
        });
        updateCustomCategoryActionButtons();
    }

    private void setupCurrencySpinner() {
        ArrayAdapter<CharSequence> currencyAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.supported_currency_codes,
                android.R.layout.simple_spinner_item
        );
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expenseCurrencySpinner.setAdapter(currencyAdapter);
    }

    private void setupPaymentMethodSpinner() {
        ArrayAdapter<CharSequence> paymentMethodAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.payment_method_names,
                android.R.layout.simple_spinner_item
        );
        paymentMethodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expensePaymentMethodSpinner.setAdapter(paymentMethodAdapter);
    }

    private void populateExpenseForm(TripExpense editingExpense) {
        expenseScreenTitleTextView.setText(R.string.edit_expense_screen_title);
        expenseScreenSubtitleTextView.setText(R.string.edit_expense_screen_subtitle);
        saveExpenseButton.setText(R.string.update_expense_button_text);
        expenseDescriptionInput.setText(editingExpense.getDescription());
        expenseAmountInput.setText(editingExpense.getOriginalAmount().toPlainString());
        exchangeRateToEuroInput.setText(editingExpense.getExchangeRateToPayerCurrency().toPlainString());
        expensePayerSpinner.setSelection(findParticipantPosition(editingExpense.getPayerParticipantId()));
        expenseCategorySpinner.setSelection(findCategoryPosition(editingExpense.getCategoryCode()));
        expenseCurrencySpinner.setSelection(findCurrencyPosition(editingExpense.getOriginalCurrencyCode()));
        expensePaymentMethodSpinner.setSelection(findPaymentMethodPosition(editingExpense.getPaymentMethodCode()));
        refreshSharedParticipantCheckboxes();
    }

    private void saveExpenseIfFormIsValid() {
        String description = expenseDescriptionInput.getText().toString().trim();
        if (description.isEmpty()) {
            expenseDescriptionInput.setError(getString(R.string.expense_description_required_error));
            expenseDescriptionInput.requestFocus();
            return;
        }

        BigDecimal originalAmount = readPositiveDecimal(expenseAmountInput, R.string.expense_amount_required_error);
        if (originalAmount == null) {
            return;
        }

        BigDecimal exchangeRateToEuro = readPositiveDecimal(exchangeRateToEuroInput, R.string.exchange_rate_to_euro_required_error);
        if (exchangeRateToEuro == null) {
            return;
        }

        int payerPosition = expensePayerSpinner.getSelectedItemPosition();
        long payerParticipantId = tripParticipants.get(payerPosition).getId();
        int categoryPosition = expenseCategorySpinner.getSelectedItemPosition();
        ExpenseCategoryOption selectedCategory = expenseCategoryOptions.get(categoryPosition);
        String categoryCode = selectedCategory.getCode();
        String categoryName = selectedCategory.getDisplayName();
        String originalCurrencyCode = expenseCurrencySpinner.getSelectedItem().toString();
        String paymentMethodCode = getSelectedPaymentMethodCode();
        List<Long> sharedParticipantIds = collectSelectedSharedParticipantIds();

        if (isEditingExistingExpense()) {
            expenseService.updateExpenseWithSelectedParticipants(
                    editingExpenseId,
                    tripId,
                    payerParticipantId,
                    categoryCode,
                    categoryName,
                    description,
                    originalAmount,
                    originalCurrencyCode,
                    paymentMethodCode,
                    exchangeRateToEuro,
                    sharedParticipantIds
            );
            Toast.makeText(this, R.string.expense_updated_message, Toast.LENGTH_SHORT).show();
        } else {
            expenseService.createExpenseWithSelectedParticipants(
                    tripId,
                    payerParticipantId,
                    categoryCode,
                    categoryName,
                    description,
                    originalAmount,
                    originalCurrencyCode,
                    paymentMethodCode,
                    exchangeRateToEuro,
                    sharedParticipantIds
            );
            Toast.makeText(this, R.string.expense_created_message, Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private List<Long> collectSelectedSharedParticipantIds() {
        List<Long> selectedParticipantIds = new ArrayList<>();
        for (CheckBox participantCheckBox : sharedParticipantCheckBoxes) {
            if (participantCheckBox.isChecked()) {
                selectedParticipantIds.add((Long) participantCheckBox.getTag());
            }
        }
        return selectedParticipantIds;
    }

    private void addCustomExpenseCategoryIfValid() {
        String categoryName = customExpenseCategoryInput.getText().toString().trim();
        if (categoryName.isEmpty()) {
            customExpenseCategoryInput.setError(getString(R.string.custom_expense_category_required_error));
            customExpenseCategoryInput.requestFocus();
            return;
        }

        for (ExpenseCategoryOption categoryOption : expenseCategoryOptions) {
            if (categoryOption.getDisplayName().equalsIgnoreCase(categoryName)) {
                expenseCategorySpinner.setSelection(findCategoryPosition(categoryOption.getCode()));
                customExpenseCategoryInput.setText("");
                Toast.makeText(this, R.string.custom_expense_category_created_message, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        ExpenseCategoryOption createdCategory = expenseCategoryService.createGlobalExpenseCategory(categoryName);
        loadExpenseCategoryOptions();
        expenseCategorySpinner.setSelection(findCategoryPosition(createdCategory.getCode()));
        customExpenseCategoryInput.setText("");
        Toast.makeText(this, R.string.custom_expense_category_created_message, Toast.LENGTH_SHORT).show();
    }

    private void updateCustomExpenseCategoryIfValid() {
        ExpenseCategoryOption selectedCategory = getSelectedExpenseCategoryOption();
        if (!isEditableGlobalCategory(selectedCategory)) {
            Toast.makeText(this, R.string.custom_expense_category_not_editable_message, Toast.LENGTH_SHORT).show();
            return;
        }

        String categoryName = customExpenseCategoryInput.getText().toString().trim();
        if (categoryName.isEmpty()) {
            customExpenseCategoryInput.setError(getString(R.string.custom_expense_category_required_error));
            customExpenseCategoryInput.requestFocus();
            return;
        }
        if (hasCategoryDisplayNameExceptCode(categoryName, selectedCategory.getCode())) {
            Toast.makeText(this, R.string.custom_expense_category_duplicate_error, Toast.LENGTH_SHORT).show();
            return;
        }

        ExpenseCategoryOption updatedCategory = expenseCategoryService.updateGlobalExpenseCategory(
                selectedCategory.getCode(),
                categoryName
        );
        if (updatedCategory == null) {
            Toast.makeText(this, R.string.custom_expense_category_duplicate_error, Toast.LENGTH_SHORT).show();
            return;
        }

        loadExpenseCategoryOptions();
        expenseCategorySpinner.setSelection(findCategoryPosition(updatedCategory.getCode()));
        customExpenseCategoryInput.setText("");
        Toast.makeText(this, R.string.custom_expense_category_updated_message, Toast.LENGTH_SHORT).show();
    }

    private void showDeleteCustomExpenseCategoryConfirmation() {
        ExpenseCategoryOption selectedCategory = getSelectedExpenseCategoryOption();
        if (!isEditableGlobalCategory(selectedCategory)) {
            Toast.makeText(this, R.string.custom_expense_category_not_editable_message, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_custom_expense_category_dialog_title)
                .setMessage(R.string.delete_custom_expense_category_dialog_message)
                .setPositiveButton(R.string.delete_expense_confirm_button_text, (dialog, which) -> deleteSelectedCustomExpenseCategory(selectedCategory))
                .setNegativeButton(R.string.cancel_button_text, null)
                .show();
    }

    private void deleteSelectedCustomExpenseCategory(ExpenseCategoryOption selectedCategory) {
        boolean deleted = expenseCategoryService.deleteGlobalExpenseCategory(selectedCategory.getCode());
        loadExpenseCategoryOptions();
        expenseCategorySpinner.setSelection(0);
        customExpenseCategoryInput.setText("");

        int messageResourceId = deleted
                ? R.string.custom_expense_category_deleted_message
                : R.string.custom_expense_category_not_editable_message;
        Toast.makeText(this, messageResourceId, Toast.LENGTH_SHORT).show();
    }

    private ExpenseCategoryOption getSelectedExpenseCategoryOption() {
        int selectedPosition = expenseCategorySpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= expenseCategoryOptions.size()) {
            return null;
        }
        return expenseCategoryOptions.get(selectedPosition);
    }

    private boolean isEditableGlobalCategory(ExpenseCategoryOption categoryOption) {
        return categoryOption != null && editableGlobalCategoryCodes.contains(categoryOption.getCode());
    }

    private void updateCustomCategoryActionButtons() {
        ExpenseCategoryOption selectedCategory = getSelectedExpenseCategoryOption();
        boolean selectedCategoryIsEditable = isEditableGlobalCategory(selectedCategory);
        updateCustomExpenseCategoryButton.setEnabled(selectedCategoryIsEditable);
        deleteCustomExpenseCategoryButton.setEnabled(selectedCategoryIsEditable);
        if (selectedCategoryIsEditable) {
            customExpenseCategoryInput.setHint(selectedCategory.getDisplayName());
        } else {
            customExpenseCategoryInput.setHint(R.string.custom_expense_category_input_hint);
        }
    }

    private boolean hasCategoryCode(String categoryCode) {
        for (ExpenseCategoryOption categoryOption : expenseCategoryOptions) {
            if (categoryOption.getCode().equals(categoryCode)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCategoryDisplayNameExceptCode(String categoryName, String ignoredCategoryCode) {
        for (ExpenseCategoryOption categoryOption : expenseCategoryOptions) {
            boolean sameCategoryCode = categoryOption.getCode().equals(ignoredCategoryCode);
            if (!sameCategoryCode && categoryOption.getDisplayName().equalsIgnoreCase(categoryName)) {
                return true;
            }
        }
        return false;
    }

    private int findParticipantPosition(long participantId) {
        for (int index = 0; index < tripParticipants.size(); index++) {
            if (tripParticipants.get(index).getId() == participantId) {
                return index;
            }
        }
        return 0;
    }

    private int findCategoryPosition(String categoryCode) {
        for (int index = 0; index < expenseCategoryOptions.size(); index++) {
            if (expenseCategoryOptions.get(index).getCode().equals(categoryCode)) {
                return index;
            }
        }
        return 0;
    }

    private int findCurrencyPosition(String currencyCode) {
        String[] currencyCodes = getResources().getStringArray(R.array.supported_currency_codes);
        for (int index = 0; index < currencyCodes.length; index++) {
            if (currencyCodes[index].equals(currencyCode)) {
                return index;
            }
        }
        return 0;
    }

    private int findPaymentMethodPosition(String paymentMethodCode) {
        String[] paymentMethodCodes = getResources().getStringArray(R.array.payment_method_codes);
        for (int index = 0; index < paymentMethodCodes.length; index++) {
            if (paymentMethodCodes[index].equals(paymentMethodCode)) {
                return index;
            }
        }
        return 0;
    }

    private String getSelectedPaymentMethodCode() {
        String[] paymentMethodCodes = getResources().getStringArray(R.array.payment_method_codes);
        int selectedPosition = expensePaymentMethodSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= paymentMethodCodes.length) {
            return paymentMethodCodes[0];
        }
        return paymentMethodCodes[selectedPosition];
    }

    private boolean isEditingExistingExpense() {
        return editingExpenseId != NEW_EXPENSE_ID;
    }

    private BigDecimal readPositiveDecimal(EditText inputField, int errorMessageResourceId) {
        String rawValue = inputField.getText().toString().trim();
        try {
            BigDecimal decimalValue = new BigDecimal(rawValue);
            if (decimalValue.compareTo(BigDecimal.ZERO) > 0) {
                return decimalValue;
            }
        } catch (NumberFormatException exception) {
            // Validation result is handled below through the input error message.
        }

        inputField.setError(getString(errorMessageResourceId));
        inputField.requestFocus();
        return null;
    }
}
