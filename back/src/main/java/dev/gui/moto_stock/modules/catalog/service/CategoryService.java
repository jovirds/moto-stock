package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.CategoryResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.CategoryEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.mapper.CategoryMapper;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final CategoryEnsurer categoryEnsurer;

    // POST
    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {

        categoryEnsurer.ensureNameNotExists(categoryRequest.name());

        Category categoryToSave = categoryMapper.toEntity(categoryRequest);
        Category savedCategory = categoryRepository.save(categoryToSave);

        return categoryMapper.toResponse(savedCategory);
    }

    // GET
    public Page<CategoryResponse> listAllCategories(String search, Pageable pageable) {
        return categoryRepository.findAllBySearch(search.trim(), pageable).map(categoryMapper::toResponse);
    }

    public CategoryResponse listCategoryById(Long id) {

        Category category = categoryEnsurer.ensureCategoryExists(id);
        return categoryMapper.toResponse(category);
    }

    public CategoryResponse listCategoryByName(String name) {

        Category category = categoryEnsurer.ensureCategoryExistsByName(name);
        return categoryMapper.toResponse(category);
    }

    // UPDATE
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest) {
        Category existingCategory = categoryEnsurer.ensureCategoryExists(id);

        categoryEnsurer.ensureNameAvailableForUpdate(categoryRequest.name(), existingCategory.getName());

        categoryMapper.updateCategoryEntityFromRequest(categoryRequest, existingCategory);
        Category updatedCategory = categoryRepository.save(existingCategory);

        return categoryMapper.toResponse(updatedCategory);
    }

    // DELETE
    @Transactional
    public void deleteCategory(Long id) {
        Category existingCategory = categoryEnsurer.ensureCategoryExists(id);

        categoryEnsurer.ensureCategoryHasNoLinkedProducts(id);

        categoryRepository.delete(existingCategory);
    }
}
