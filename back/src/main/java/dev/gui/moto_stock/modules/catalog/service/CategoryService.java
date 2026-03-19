package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.CategoryResponse;
import dev.gui.moto_stock.modules.catalog.ensurer.CategoryEnsurer;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.mapper.CategoryMapper;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;

    private final CategoryEnsurer categoryEnsurer;

    // POST
    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest){

        categoryEnsurer.ensureNameNotExists(categoryRequest.name());

        Category categoryToSave = categoryMapper.toEntity(categoryRequest);

        Category savedCategory = categoryRepository.save(categoryToSave);

        return categoryMapper.toResponse(savedCategory);
    }

    // GET
    public List<CategoryResponse> listAllCategories(){
        List<Category> categories = categoryRepository.findAll();

        return categories
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public CategoryResponse listCategoryById(Long id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + id));

        return categoryMapper.toResponse(category);
    }

    public CategoryResponse listCategoryByName(String name){
        Category category = categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o nome: " + name));

        return categoryMapper.toResponse(category);
    }

    // UPDATE
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest){
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + id));

        categoryEnsurer.ensureNameAvailableForUpdate(categoryRequest.name(), existingCategory.getName());

        categoryMapper.updateCategoryEntityFromRequest(categoryRequest, existingCategory);

        Category updatedCategory = categoryRepository.save(existingCategory);

        return categoryMapper.toResponse(updatedCategory);
    }

    // DELETE
    @Transactional
    public void deleteCategory(Long id){
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + id));

        categoryRepository.delete(existingCategory);
    }
}