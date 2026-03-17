package dev.gui.moto_stock.modules.catalog.service;

import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.CategoryResponse;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.mapper.CategoryMapper;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;


    //POST
    public CategoryResponse createCategory(CategoryRequest categoryRequest){

        Category categoryToSave = categoryMapper.toEntity(categoryRequest);

        Category savedCategory = categoryRepository.save(categoryToSave);

        return categoryMapper.toResponse(savedCategory);
    }

    //GET
    public List<CategoryResponse> listAllCategories(){
        List<Category> categories = categoryRepository.findAll();

        return categories
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public CategoryResponse listCategoryById(Long id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + id));

        return categoryMapper.toResponse(category);
    }

    public CategoryResponse listCategoryByName(String name){
        Category category = categoryRepository.findByName(name);

        return categoryMapper.toResponse(category);
    }

    //UPDATE
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest){
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + id));

        categoryMapper.updateCategoryEntityFromRequest(categoryRequest, existingCategory);

        Category updatedCategory = categoryRepository.save(existingCategory);

        return categoryMapper.toResponse(updatedCategory);
    }

    //DELETE
    public void deleteCategory(Long id){
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + id));

        categoryRepository.delete(existingCategory);
    }

}
