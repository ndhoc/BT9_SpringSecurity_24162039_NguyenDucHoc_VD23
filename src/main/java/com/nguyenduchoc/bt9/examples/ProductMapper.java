package com.nguyenduchoc.bt9.examples;


import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    ProductForm toForm(Product product);

    @Mapping(target = "owner", ignore = true)
    void update(ProductForm form, @MappingTarget Product product);
}
