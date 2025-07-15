package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.request.ColorTagRequest;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.entity.ColorTag;

import java.util.List;

public interface ColorTagService {
    List<ColorTagResponse> getAllColorTags();
    void addColorTag(ColorTagRequest colorTagRequest);
    void deleteColorTag(Long id);
    ColorTag getColorTagById(Long id);
    void updateColorTag(Long id, ColorTagRequest colorTagRequest);
}
