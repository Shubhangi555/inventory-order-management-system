package com.shubhangi.inventorymanagement.service;

import com.shubhangi.inventorymanagement.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import com.shubhangi.inventorymanagement.dto.CategoryRequest;
import com.shubhangi.inventorymanagement.dto.CategoryResponse;
import com.shubhangi.inventorymanagement.entity.Category;
import com.shubhangi.inventorymanagement.exception.ResourceNotFoundException;
import com.shubhangi.inventorymanagement.exception.DuplicateResourceException;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponse createCategory(CategoryRequest request) {

    // Prevent duplicate category names.
    if (categoryRepository.existsByName(request.getName())) {
        throw new DuplicateResourceException("Category name already exists");
    }

    Category category = new Category();
    category.setName(request.getName());
    category.setDescription(request.getDescription());

    Category savedCategory = categoryRepository.save(category);

    return new CategoryResponse(
            savedCategory.getId(),
            savedCategory.getName(),
            savedCategory.getDescription(),
            savedCategory.getCreatedAt()
    );
}

public List<CategoryResponse> getAllCategories() {

    return categoryRepository.findAll()
            .stream()
            .map(category -> new CategoryResponse(
                    category.getId(),
                    category.getName(),
                    category.getDescription(),
                    category.getCreatedAt()
            ))
            .toList();
}

public CategoryResponse getCategoryById(Long id) {

    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + id
            ));

    return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.getCreatedAt()
    );
}

public CategoryResponse updateCategory(Long id, CategoryRequest request) {

    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + id
            ));

    // Check for duplicates only if the name is being changed.
    if (!category.getName().equalsIgnoreCase(request.getName())
            && categoryRepository.existsByName(request.getName())) {
        throw new DuplicateResourceException("Category name already exists");
    }

    category.setName(request.getName());
    category.setDescription(request.getDescription());

    Category updatedCategory = categoryRepository.save(category);

    return new CategoryResponse(
            updatedCategory.getId(),
            updatedCategory.getName(),
            updatedCategory.getDescription(),
            updatedCategory.getCreatedAt()
    );
}

public void deleteCategory(Long id) {

    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + id
            ));

    categoryRepository.delete(category);
}
}