package com.personal_finance.personal_finance.controller;


import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.request.ColorTagRequest;
import com.personal_finance.personal_finance.dto.ColorTagResponse;
import com.personal_finance.personal_finance.service.ColorTagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/color-tags")
@Tag(name = "Authentication", description = "Operations related to color tags.")
public class ColorTagController {

    private final ColorTagService colorTagService;

    public ColorTagController(ColorTagService colorTagService) {
        this.colorTagService = colorTagService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ColorTagResponse>>> getColorTags() {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                true,
                "Success",
                colorTagService.getAllColorTags()
        ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> addColorTag(@Valid @RequestBody ColorTagRequest colorTagRequest) {
        colorTagService.addColorTag(colorTagRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Color tag created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateColorTag(@PathVariable Long id, @Valid @RequestBody ColorTagRequest colorTagRequest) {
        colorTagService.updateColorTag(id, colorTagRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Color tag updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteColorTag(@PathVariable Long id) {
        colorTagService.deleteColorTag(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Color tag deleted successfully"));
    }


}
