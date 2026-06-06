package dev.gui.moto_stock.modules.catalog.controller;

import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.CategoryResponse;
import dev.gui.moto_stock.modules.catalog.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    //POST
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@RequestBody @Valid CategoryRequest categoryRequest){

        CategoryResponse createdCategory = categoryService.createCategory(categoryRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }
    //GET
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> lisAllCategories(){

        List<CategoryResponse> categories = categoryService.listAllCategories();

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> listCategoryById(@PathVariable("id") Long id){

        CategoryResponse categoryById = categoryService.listCategoryById(id);

        return ResponseEntity.ok(categoryById);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<CategoryResponse> listCategoryByName(@PathVariable("name") String name){

        CategoryResponse categoryById = categoryService.listCategoryByName(name);

        return ResponseEntity.ok(categoryById);
    }

    //UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable("id") Long id, @RequestBody @Valid CategoryRequest categoryRequest){

        CategoryResponse updatedCategory = categoryService.updateCategory(id, categoryRequest);

        return ResponseEntity.ok(updatedCategory);
    }

    //DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<CategoryResponse> deleteCategory(@PathVariable Long id){

        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }


}
