package dev.gui.moto_stock.modules.catalog.mapper;

import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
import dev.gui.moto_stock.modules.catalog.dto.response.CategoryResponse;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CategoryRequest request);

    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateCategoryEntityFromRequest(
            CategoryRequest request,
            @MappingTarget Category category
    );
}
