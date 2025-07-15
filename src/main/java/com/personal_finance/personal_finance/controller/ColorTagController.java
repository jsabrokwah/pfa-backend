package com.personal_finance.personal_finance.controller;


import com.personal_finance.personal_finance.dto.request.ColorTagRequest;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.service.ColorTagService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/color-tags")
public class ColorTagController {

    private final ColorTagService colorTagService;

    public ColorTagController(ColorTagService colorTagService) {
        this.colorTagService = colorTagService;
    }

    @GetMapping
    public ResponseEntity<List<ColorTagResponse>> getColorTags() {
        return ResponseEntity.ok(colorTagService.getAllColorTags());
    }

    @PostMapping
    public void addColorTag(@Valid @RequestBody ColorTagRequest colorTagRequest) {
        colorTagService.addColorTag(colorTagRequest);
    }

    @PutMapping("/{id}")
    public void updateColorTag(@PathVariable Long id, @Valid @RequestBody ColorTagRequest colorTagRequest) {
        colorTagService.updateColorTag(id, colorTagRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteColorTag(@PathVariable Long id) {
        colorTagService.deleteColorTag(id);
    }


}
