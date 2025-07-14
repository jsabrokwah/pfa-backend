package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.dto.transaction.request.CategoryRequest;
import com.personal_finance.personal_finance.dto.transaction.response.CategoryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.CustomApiResponse;
import com.personal_finance.personal_finance.service.transaction.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Override
    public CustomApiResponse<CategoryResponse> createCategory(CategoryRequest requestBody) {
        return null;
    }

    @Override
    public CustomApiResponse<List<CategoryResponse>> getAllCategories() {
        return null;
    }
}
