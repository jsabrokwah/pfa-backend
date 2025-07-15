package com.personal_finance.personal_finance.services;

import com.personal_finance.personal_finance.dto.ColorTagRequest;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.entities.ColorTag;

import java.util.List;

public interface ColorTagService {
    List<ColorTagResponse> getAllColorTags();
    void addColorTag(ColorTagRequest colorTagRequest);
    void deleteColorTag(Long id);
    ColorTag getColorTagById(Long id);
    void updateColorTag(Long id, ColorTagRequest colorTagRequest);
}
