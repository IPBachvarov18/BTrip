package bg.f113493.travelexpenses.service;

import android.content.Context;

import bg.f113493.travelexpenses.data.ExpenseCategoryRepository;
import bg.f113493.travelexpenses.model.ExpenseCategoryOption;

/**
 * Holds validation and naming rules for custom expense categories.
 */
public class ExpenseCategoryService {
    private static final String CUSTOM_CATEGORY_CODE_PREFIX = "CUSTOM_";

    private final ExpenseCategoryRepository expenseCategoryRepository;

    public ExpenseCategoryService(Context context) {
        expenseCategoryRepository = new ExpenseCategoryRepository(context);
    }

    public ExpenseCategoryOption createGlobalExpenseCategory(String categoryName) {
        String trimmedCategoryName = categoryName.trim();
        ExpenseCategoryOption existingCategory = expenseCategoryRepository.findGlobalExpenseCategoryByName(trimmedCategoryName);
        if (existingCategory != null) {
            return existingCategory;
        }

        String categoryCode = CUSTOM_CATEGORY_CODE_PREFIX + System.currentTimeMillis();
        return expenseCategoryRepository.insertGlobalExpenseCategory(categoryCode, trimmedCategoryName);
    }

    public ExpenseCategoryOption updateGlobalExpenseCategory(String categoryCode, String categoryName) {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            return null;
        }
        if (categoryName == null) {
            return null;
        }

        String trimmedCategoryName = categoryName.trim();
        if (trimmedCategoryName.isEmpty()) {
            return null;
        }

        ExpenseCategoryOption currentCategory = expenseCategoryRepository.findGlobalExpenseCategoryByCode(categoryCode);
        if (currentCategory == null) {
            return null;
        }

        ExpenseCategoryOption matchingCategory = expenseCategoryRepository.findGlobalExpenseCategoryByName(trimmedCategoryName);
        if (matchingCategory != null && !matchingCategory.getCode().equals(categoryCode)) {
            return null;
        }

        return expenseCategoryRepository.updateGlobalAndTripCategoryNames(
                categoryCode,
                trimmedCategoryName,
                currentCategory.getId()
        );
    }

    public boolean deleteGlobalExpenseCategory(String categoryCode) {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            return false;
        }

        return expenseCategoryRepository.deleteGlobalExpenseCategoryByCode(categoryCode);
    }
}
