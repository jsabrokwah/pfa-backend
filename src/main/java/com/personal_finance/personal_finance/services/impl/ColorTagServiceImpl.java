package com.personal_finance.personal_finance.services.impl;


import com.personal_finance.personal_finance.dto.ColorTagRequest;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.entities.ColorTag;
import com.personal_finance.personal_finance.exceptions.ResourceNotFound;
import com.personal_finance.personal_finance.mappers.ColorTagMapper;
import com.personal_finance.personal_finance.repositories.ColorTagRepository;
import com.personal_finance.personal_finance.services.ColorTagService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class ColorTagServiceImpl implements ColorTagService {

    private final ColorTagRepository colorTagRepository;

    public ColorTagServiceImpl(ColorTagRepository colorTagRepository) {
        this.colorTagRepository = colorTagRepository;
    }

    @Override
    public ColorTag getColorTagById(Long id) {
        return colorTagRepository.findColorTagById(id)
                .orElseThrow(()-> new ResourceNotFound("ColorTag Not Found"));
    }

    @Override
    public List<ColorTagResponse> getAllColorTags() {
        return colorTagRepository.findAll()
                .stream().map(ColorTagMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void addColorTag(ColorTagRequest colorTagRequest) {
        ColorTag colorTag = ColorTag.builder()
                .label(colorTagRequest.label())
                .hexCode(colorTagRequest.hexCode())
                .build();
        colorTagRepository.save(colorTag);
    }

    @Override
    public void deleteColorTag(Long id) {
        ColorTag colorTag = getColorTagById(id);
        colorTagRepository.delete(colorTag);
    }

    @Override
    public void updateColorTag(Long id, ColorTagRequest colorTagRequest) {
        ColorTag oldColorTag = getColorTagById(id);
        oldColorTag.setHexCode(colorTagRequest.hexCode());
        oldColorTag.setLabel(colorTagRequest.label());
        colorTagRepository.save(oldColorTag);
    }
}
