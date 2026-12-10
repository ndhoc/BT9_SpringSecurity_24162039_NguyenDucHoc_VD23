package com.nguyenduchoc.bt9.legacy.service;

import java.util.List;
import com.nguyenduchoc.bt9.legacy.entity.Category;

public interface CategoryService {
    void insert(Category category);
    void edit(Category category);
    void delete(int id);
    Category get(int id);
    Category get(String name);
    List<Category> getAll();
    List<Category> search(String keyword);
    long count();
}
