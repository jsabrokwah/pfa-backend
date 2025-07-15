package com.personal_finance.personal_finance.mappers;

import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.entities.ColorTag;

public class ColorTagMapper {

    public static ColorTagResponse toResponse(ColorTag tag) {
        return new ColorTagResponse(
                tag.getId(),
                tag.getHexCode(),
                tag.getLabel()
        );
    }
}
