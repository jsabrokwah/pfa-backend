package com.personal_finance.personal_finance.service.transaction;

import com.personal_finance.personal_finance.dto.transaction.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CategoryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;

import java.util.List;

public interface CategoryService {
    CustomApiResponse<CategoryResponse> createCategory(CategoryRequest requestBody);
    CustomApiResponse<List<CategoryResponse>> getAllCategories();
}
