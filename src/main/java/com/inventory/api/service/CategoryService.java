package com.inventory.api.service;

import com.inventory.api.exception.ConflictException;
import com.inventory.api.exception.ResourceNotFoundException;
import com.inventory.api.model.dto.request.CategoryCreateRequest;
import com.inventory.api.model.dto.request.CategoryUpdateRequest;
import com.inventory.api.model.dto.response.CategoryResponse;
import com.inventory.api.model.entities.Category;
import com.inventory.api.repository.CategoryRepository;
import com.inventory.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CategoryResponse create(CategoryCreateRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("SKU já cadastrado");
        }

        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));
        return toResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse update(Long categoryId, CategoryUpdateRequest request) {
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (request.name() != null) {
            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(),categoryId)) {
                throw new ConflictException("SKU já cadastrado");
            }
        }

        if (request.name() != null) {
            existingCategory.setName(request.name());
        }

        if (request.description() != null) {
            existingCategory.setDescription(request.description());
        }

        return toResponse(existingCategory);
    }

    @Transactional
    public void deleteById(Long categoryId) {
        findById(categoryId);
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new ConflictException("Não é possível excluir uma categoria que possui produtos");
        }

        categoryRepository.deleteById(categoryId);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
