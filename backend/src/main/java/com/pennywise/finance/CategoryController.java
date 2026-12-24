package com.pennywise.finance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public record CreateCategoryRequest(
            @NotBlank String name,
            @NotBlank String type,
            String icon,
            String color
    ) {}

    @GetMapping
    public ResponseEntity<List<CategoryEntity>> list(Authentication auth) {
        return ResponseEntity.ok(categoryRepository.findAvailableForUser(auth.getName()));
    }

    @PostMapping
    public ResponseEntity<CategoryEntity> create(
            Authentication auth,
            @Valid @RequestBody CreateCategoryRequest request
    ) {
        CategoryEntity cat = new CategoryEntity();
        cat.setUserId(auth.getName());
        cat.setName(request.name().trim());
        cat.setType(request.type().toUpperCase());
        cat.setIcon(request.icon() != null ? request.icon() : "tag");
        cat.setColor(request.color() != null ? request.color() : "#004352");
        cat.setSystem(false);
        return ResponseEntity.status(201).body(categoryRepository.save(cat));
    }
}
