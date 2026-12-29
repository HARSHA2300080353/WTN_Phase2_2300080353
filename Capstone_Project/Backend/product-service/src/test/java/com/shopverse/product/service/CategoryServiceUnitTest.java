package com.shopverse.product.service;

import com.shopverse.product.dto.CategoryRequest;
import com.shopverse.product.entity.Category;
import com.shopverse.product.repository.CategoryRepository;
import com.shopverse.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceUnitTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategorySuccessfully() {

        CategoryRequest request = mock(CategoryRequest.class);

        when(request.name()).thenReturn(" Electronics ");
        when(request.description()).thenReturn("Electronic products");

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertNotNull(categoryService.createCategory(request));

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);

        verify(categoryRepository).save(captor.capture());

        assertEquals("Electronics", captor.getValue().getName());
    }

    @Test
    void rejectDuplicateCategory() {

        CategoryRequest request = mock(CategoryRequest.class);

        when(request.name()).thenReturn("Electronics");

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.createCategory(request));

        assertEquals(409, exception.getStatusCode().value());

        verify(categoryRepository, never())
                .save(any(Category.class));
    }

    @Test
    void retrieveCategories() {

        Category category = new Category();
        category.setName("Electronics");

        when(categoryRepository.findAll(
                Sort.by("name").ascending()))
                .thenReturn(List.of(category));

        assertEquals(
                1,
                categoryService.getAllCategories().size());
    }

    @Test
    void rejectMissingCategory() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.getCategoryById(99L));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void rejectDeletingCategoryContainingProducts() {

        Category category = new Category();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.deleteCategory(1L));

        assertEquals(409, exception.getStatusCode().value());

        verify(categoryRepository, never()).delete(category);
    }

    @Test
    void deleteEmptyCategorySuccessfully() {

        Category category = new Category();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }
}