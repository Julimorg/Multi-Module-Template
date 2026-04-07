package com.ecommerce.module.product.mapper;

import com.ecommerce.common.dto.response.product.ProductResponse;
import com.ecommerce.infrastructure.database.entity.product.ProductEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    @Mapping(target = "categoryName", source = "category.name")
    ProductResponse toResponse(ProductEntity entity);

    List<ProductResponse> toResponseList(List<ProductEntity> entities);

    // Update entity từ request — chỉ update field không null
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(Object request, @MappingTarget ProductEntity entity);
}
