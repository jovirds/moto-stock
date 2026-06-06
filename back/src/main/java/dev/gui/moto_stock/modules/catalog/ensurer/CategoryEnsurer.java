package dev.gui.moto_stock.modules.catalog.ensurer;

import dev.gui.moto_stock.core.exception.BusinessRuleException;
import dev.gui.moto_stock.core.exception.ResourceNotFoundException;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryEnsurer {

    private final CategoryRepository categoryRepository;

    private final ProductRepository productRepository;

    public void ensureNameNotExists(String name) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new BusinessRuleException("Já existe uma categoria cadastrada com o nome: " + name);
        }
    }

    public void ensureNameAvailableForUpdate(String newName, String existingName) {
        if (!existingName.equalsIgnoreCase(newName) && categoryRepository.findByName(newName).isPresent()) {
            throw new BusinessRuleException("Já existe outra categoria cadastrada com o nome: " + newName);
        }
    }

    public void ensureCategoryHasNoLinkedProducts(Long categoryId) {
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new BusinessRuleException("Categoria não pode ser excluída porque possui produtos vinculados.");
        }
    }

    public Category ensureCategoryExists(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o ID: " + id));
    }

    public Category ensureCategoryExistsByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o nome: " + name));
    }
}
