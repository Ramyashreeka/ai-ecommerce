package com.example.smart_ecommerce.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.smart_ecommerce.entity.Category;
import com.example.smart_ecommerce.repository.CategoryRepository;

@SpringBootTest
@AutoConfigureMockMvc  //to simulate HTTP requests
@ActiveProfiles("test") //uses seperate test database
public class CategoryControllerTest {
	
	@Autowired
	private MockMvc mockMvc; //tool to test controller endpoints
	@Autowired
	private CategoryRepository categoryRepository;
	private Long categoryId;
	
	
	@Test
	void getAllCategories_ShouldReturnCategories() throws Exception{
		mockMvc.perform(get("/categories")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
	}
	
	@BeforeEach
	void setUp() {
		Category category=categoryRepository.save(new Category(null, "Electronics", "Test category"));
		categoryId=category.getId();
	}
	@Test
	void getCategoryById_ShouldReturnCategory() throws Exception {
	    Long id = categoryId;
	    mockMvc.perform(get("/categories/" + id))
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.id").value(id))
	        .andExpect(jsonPath("$.name").value("Electronics"));
	}
	
	@Test
	void saveCategory_ShouldCreateCategory() throws Exception {
	    String requestBody = """
	            {
	                "name": "Furniture",
	                "description": "Home furniture"
	            }
	            """;

	    mockMvc.perform(post("/categories")
	            .contentType(MediaType.APPLICATION_JSON)
	            .content(requestBody))
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.id").exists())
	        .andExpect(jsonPath("$.name").value("Furniture"))
	        .andExpect(jsonPath("$.description").value("Home furniture"));
	}
	@Test
	void updateCategory_ShouldUpdateCategory() throws Exception {
	    String requestBody = """
	            {
	                "name": "Updated Electronics",
	                "description": "Updated category description"
	            }
	            """;

	    mockMvc.perform(put("/categories/" + categoryId)
	            .contentType(MediaType.APPLICATION_JSON)
	            .content(requestBody))
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.id").value(categoryId))
	        .andExpect(jsonPath("$.name").value("Updated Electronics"))
	        .andExpect(jsonPath("$.description").value("Updated category description"));
	}
	
	@Test
	void deleteCategory_ShouldDeleteCategory() throws Exception {
	    Long id= categoryId;

	    mockMvc.perform(delete("/categories/" + id))
	        .andExpect(status().isNoContent());
	}
	
}
