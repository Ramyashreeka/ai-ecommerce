package com.example.smart_ecommerce.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.smart_ecommerce.entity.Category;
import com.example.smart_ecommerce.exception.ErrorResponse;
import com.example.smart_ecommerce.exception.ProductNotFoundException;
import com.example.smart_ecommerce.repository.CategoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;
    //@Autowired
	//private ObjectMapper objectMapper;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @BeforeEach
    void setUp() {
    	categoryRepository.save( new Category(null, "Electronics", "Test Category"));
    }
    
    @Test
    void getAllProducts_ShouldReturnProducts() throws Exception {

        mockMvc.perform(get("/products"))//simulates client calling API
            .andExpect(status().isOk())// checks whether the API returns HTTP 200
            .andExpect(jsonPath("$").isArray());//checks whether the response is a JSON Array

    }
    
    @Test
    void getProductById_WhenProductDoesNotExist_ShouldReturnProductNotFound() throws Exception {

        mockMvc.perform(get("/products/999999"))//by id
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Product not found with id:999999"));//checks the returned product has id 1
        	

    }
    
    @Test
    void searchProducts_ShouldReturnResults() throws Exception {

        mockMvc.perform(get("/products/search")
                .param("name", "Mouse"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());

    }
    
    @Test
    void getProductsSortedByPrice_ShouldReturnList() throws Exception {

        mockMvc.perform(get("/products/sorted"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

    }
    @Test
    void getProductsWithPagination_ShouldReturnPage() throws Exception {

        mockMvc.perform(get("/products/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "price")
                .param("direction", "asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());

    }
    @Test
    void getProductsWithPagination_WhenSizeExceeds50_ShouldReturnSuccessfully() throws Exception {

        mockMvc.perform(get("/products/page")
                .param("page", "0")
                .param("size", "100"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());

    }
    @Test
    void saveProduct_ShouldCreateProduct() throws Exception {

        String requestBody = """
            {
                "name": "Integration Test Mouse",
                "price": 899.0,
                "description": "Test product",
                "stock": 20,
                "categoryId": 1
            }
            """;

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/products")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("Integration Test Mouse"));
    }
  
    @Test
    void updateProduct_ShouldUpdateProduct() throws Exception {
    	
    	
        String createRequest = """
            {
                "name": "Mouse Before Update",
                "price": 899.0,
                "description": "Original product",
                "stock": 20,
                "categoryId": 1
            }
            """;

        String response = mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                    .post("/products")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(createRequest))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        
        System.out.println(response);

        Long productId = tools.jackson.databind.json.JsonMapper.builder().build().readTree(response)
               .get("id")
                .asLong();

        String updateRequest = """
            {
                "name": "Mouse After Update",
                "price": 999.0,
                "description": "Updated product",
                "stock": 25,
                "categoryId": 1
            }
            """;

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                    .put("/products/" + productId)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .content(updateRequest))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Mouse After Update"))
        	.andExpect(jsonPath("$.price").value(999.0))
        	.andExpect(jsonPath("$.stock").value(25));
    }
    
    @ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleProductNotFoundException(ProductNotFoundException ex) {

	    ErrorResponse error = new ErrorResponse(
	        404,
	        ex.getMessage(),
	        java.time.LocalDateTime.now().toString()
	    );

	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
}