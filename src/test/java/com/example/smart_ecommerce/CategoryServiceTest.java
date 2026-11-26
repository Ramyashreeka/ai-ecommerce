package com.example.smart_ecommerce;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import  static org.junit.jupiter.api.Assertions.assertEquals;
import  static org.junit.jupiter.api.Assertions.assertNotNull;
import  static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.verify;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.smart_ecommerce.dto.CategoryRequest;
import com.example.smart_ecommerce.dto.CategoryResponse;
import com.example.smart_ecommerce.entity.Category;
import com.example.smart_ecommerce.repository.CategoryRepository;
import com.example.smart_ecommerce.service.CategoryService;
import com.example.smart_ecommerce.exception.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
	
	//creates fake repository
	@Mock
	private CategoryRepository categoryRepository;
	
	//supplies that fake repo to the CategorySErvice
	@InjectMocks
	private CategoryService categoryService;
	
	@Test
	void getCategoryById_WhenCategoryExists_ShouldReturnCategory() {
		//create a sample category
		Category category= new Category();
		category.setName("Electronics");
		
		//simulate finding category Id
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
		
		//call the service method
		CategoryResponse response= categoryService.getCategoryById(1L);
		
		//check the response
		assertNotNull(response);
		assertEquals("Electronics", response.getName());
		
		//verify the repository call
		verify(categoryRepository). findById(1L);
	}
	
	//test for category does not exist
	@Test
	void getCategoryById_WhenCategoryDoesNotExist_ShouldThrowException() {
		
		//tell mockito that category ID 999 does not exist
		when(categoryRepository.findById(999L)).thenReturn(Optional.empty());
		
		//check the expected exception is thrown
		assertThrows(CategoryNotFoundException.class,()->categoryService.getCategoryById(999L));
		
		//verify the repo was actually called
		verify(categoryRepository).findById(999L);
	}
	
	//test saveCategory
	@Test
	void saveCategory_ShouldReturnSavedCategory() {
		//create the request containing category details
		CategoryRequest request = new CategoryRequest();
		request.setName("Electronics");
		request.setDescription("Electronic products");
		
		//tell mockito what the repo should return
		when(categoryRepository.save(any(Category.class))).thenAnswer(invocation-> invocation.getArgument(0));
		
		//Call the real service method
		CategoryResponse response = categoryService.saveCategory(request);
		
		//check the response
		assertNotNull(response);
		assertEquals("Electronics", response.getName());
		assertEquals("Electronic products", response.getDescription());
		
		//verify that save was called
		verify(categoryRepository).save(any(Category.class));
	}
	
	//test getAllCategories
	@Test
	void getAllCategories_ShouldReturnAllCategories() {
		    // 1. Create two sample categories
		    Category category1 = new Category();
		    category1.setName("Electronics");
		    category1.setDescription("Electronic products");

		    Category category2 = new Category();
		    category2.setName("Furniture");
		    category2.setDescription("Furniture products");

		    // 2. Tell Mockito to return both categories
		    when(categoryRepository.findAll())
		            .thenReturn(java.util.List.of(category1, category2));

		    // 3. Call the service method
		    java.util.List<CategoryResponse> response =
		            categoryService.getAllCategories();

		    // 4. Check the results
		    assertNotNull(response);
		    assertEquals(2, response.size());

		    assertEquals("Electronics", response.get(0).getName());
		    assertEquals("Furniture", response.get(1).getName());

		    // 5. Verify that the repository was called
		    verify(categoryRepository).findAll();
		}
	//test getAllCategories when categories does not exist
	@Test
	void getAllCategories_WhenNoCategoriesExist_ShouldReturnEmptyList() {
		
		//tell mockito that no categories exist
		when(categoryRepository.findAll()).thenReturn(Collections.emptyList());
		
		//call the service
		List<CategoryResponse> response = categoryService.getAllCategories();
		
		//check that the response is not null
		assertNotNull(response);
		
		//check that the response contains zero categories
		assertEquals(0, response.size());
		
		//verify the repo was called
		verify(categoryRepository).findAll();
	}
	
	//test updateCategory
	@Test
	void updateCategory_WhenCategoryExists_ShouldUpdateCategory() {
		//creates an existing category for the test
		Category category= new Category(1L, "Electronics", "Electronic items");
		
		//request contains the new name and description
		CategoryRequest request = new CategoryRequest();
		request.setName("Gaming");
		request.setDescription("Gaming products");
		
		//tells mockito to pretend category ID 1 exists
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
		//tells mockito to return the updated category
		when(categoryRepository.save(any(Category.class))).thenAnswer(invocation->invocation.getArgument(0));
		
		CategoryResponse response = categoryService.updateCategory(1L, request);
		
		assertNotNull(response);
		//checks that the returned response contains the updated values
		assertEquals("Gaming", response.getName());
		assertEquals("Gaming products", response.getDescription());
		
		//checks that the service called the repository methods
		verify(categoryRepository).findById(1L);
		verify(categoryRepository).save(any(Category.class));	
	}
	
	//test updating a category that does not exist
	@Test
	void updateCategory_WhenCategoryDoesNotExist_ShouldThrowException() {
	    CategoryRequest request = new CategoryRequest();
	    request.setName("Gaming");
	    request.setDescription("Gaming products");

	    when(categoryRepository.findById(99L))
	            .thenReturn(Optional.empty());

	    assertThrows(CategoryNotFoundException.class, () -> {
	        categoryService.updateCategory(99L, request);
	    });

	    verify(categoryRepository).findById(99L);
	}
	
	//test deleting an existing category
	@Test
	void deleteCategory_WhenCategoryExists_ShouldDeleteCategory() {
		Category category = new Category(1L, "Electronics", "Electronic items");
		
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
		categoryService.deleteCategory(1L);
		
		verify(categoryRepository).findById(1L);
		verify(categoryRepository).deleteById(1L);
	}


//test deleting a category that does not exist
@Test
void deleteCategory_WhenCategoryDoesNotExist_ShouldThrowException() {

    // Tell Mockito that category ID 99 doesn't exist
    when(categoryRepository.findById(99L))
            .thenReturn(Optional.empty());

    // Check that the expected exception is thrown
    assertThrows(
            CategoryNotFoundException.class,
            () -> categoryService.deleteCategory(99L)
    );

    // Verify that the category was searched for
    verify(categoryRepository).findById(99L);

    // Verify that deletion was NOT attempted
    verify(categoryRepository, org.mockito.Mockito.never())
            .deleteById(99L);
}
}