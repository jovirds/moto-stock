package dev.gui.moto_stock.modules.catalog.ensurer;

import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryEnsurer {

    private final CategoryRepository categoryRepository;

    public void ensureNameNotExists(String name) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Já existe uma categoria cadastrada com o nome: " + name);
        }
    }

    public void ensureNameAvailableForUpdate(String newName, String existingName) {
        if (!existingName.equalsIgnoreCase(newName) && categoryRepository.findByName(newName).isPresent()) {
            throw new IllegalArgumentException("Já existe outra categoria cadastrada com o nome: " + newName);
        }
    }
}