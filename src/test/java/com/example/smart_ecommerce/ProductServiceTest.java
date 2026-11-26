package com.example.smart_ecommerce;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import com.example.smart_ecommerce.dto.ProductRequest;
import com.example.smart_ecommerce.dto.ProductResponse;
import com.example.smart_ecommerce.entity.Category;
import com.example.smart_ecommerce.entity.Product;
import com.example.smart_ecommerce.exception.*;
import com.example.smart_ecommerce.repository.CategoryRepository;
import com.example.smart_ecommerce.repository.ProductRepository;
import com.example.smart_ecommerce.service.ProductService;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;
	
	@Mock
	private CategoryRepository categoryRepository;
	
	@InjectMocks
	private ProductService productService;
	
	//test retrieving a product by ID
	@Test
	void getProductById_WhenProductExists_ShouldReturnProduct() {
		Product product = new Product();
		product.setName("Laptop");
		product.setPrice(50000.0);
		
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		
		ProductResponse response = productService.getProductById(1L);
				
		assertNotNull(response);
		assertEquals("Laptop", response.getName());
		assertEquals(50000.0,response.getPrice());
		
		verify(productRepository).findById(1L);
	}
	
	//tset when a product does not exist
	@Test
	void getProductById_WhenProductDoesNotExist_ShouldThrowException() {
		when(productRepository.findById(9999L)).thenReturn(Optional.empty());//tells mockito that repository found no product
		assertThrows(ProductNotFoundException.class, ()-> productService.getProductById(9999L));//checks that the service throws ProductNotFoundException
		verify(productRepository).findById(9999L);//checks that the service searched for the requested ID
	}
	
	//test save product
	@Test
	void saveProduct_ShouldReturnSavedProduct() {
		ProductRequest request = new ProductRequest();//the DTO that has details the client wants to save
		//sample product data
		request.setName("Laptop");
		request.setPrice(50000.0);
		
		//create sample category
		Category category = new Category();
		category.setName("Electronics");
		
		//Tell Mockito what category to return
		when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.of(category));
		
		//configures the mocked repo's response when the service tries to save a product
		when(productRepository.save(any(Product.class))).thenAnswer(invocation->{
			Product savedProduct = invocation.getArgument(0);
			return savedProduct;//returns the same product that the service passes to the repo
		});
		ProductResponse response = productService.saveProduct(request);//executes actual service logic
		assertNotNull(response);
		assertEquals("Laptop", response.getName());//checks the response contains the expected product name and price
		assertEquals(50000.0,response.getPrice());
		
		verify(productRepository).save(any(Product.class));//confirms that the service called the repository's save method
		
	}
	
	//test getAllProducts
	@Test
	void getAllProducts_ShouldReturnAllProducts() {
		Product product1 = new Product();
		product1.setName("Laptop");
		product1.setPrice(50000.0);
		
		Product product2 = new Product();
		product2.setName("Phone");
		product2.setPrice(20000.0);
		
		when(productRepository.findAll()).thenReturn(List.of(product1, product2));
		var response = productService.getAllProducts();
		
		assertNotNull(response);
		assertEquals(2, response.size());//checks the service returns 2 products
		
		verify(productRepository).findAll();//confirms that the repo's findAll method was called
	}
	
	//Test product pagination
	@Test
	void getProductsWithPagination_ShouldReturnPageOfProducts() {
		//request the first page with 2 products per page
		Pageable pageable = PageRequest.of(0,  2);
		
		//create 2 sample products
		Product product1 = new Product();
		product1.setName("Laptop");
		product1.setPrice(50000.0);
		
		Product product2 = new Product();
		product2.setName("Phone");
		product2.setPrice(20000.0);
		
		//create a fake page containing both products
		Page<Product> productPage = new PageImpl<>(List.of(product1, product2),pageable,2);
		
		//tell mockito waht the repo should return
		when(productRepository.findAll(pageable)).thenReturn(productPage);
		
		//call the service method
		Page<ProductResponse> response=productService.getProductsWithPagination(pageable);
		
		//check the results
		assertNotNull(response);
		assertEquals(2, response.getTotalElements());
		assertEquals(2, response.getContent().size());
		assertEquals("Laptop", response.getContent().get(0).getName());
		
		//verify the repository was called
		verify(productRepository).findAll(pageable);
		
	}
	
	//tset products sorted by price
	@Test
	void getProductsSortedByPrice_ShouldReturnProductsInDescendingOrder() {
		
		//create 3 sample products
		Product laptop = new Product();
		laptop.setName("Laptop");
		laptop.setPrice(50000.0);
		
		Product phone = new Product();
		phone.setName("Phone");
		phone.setPrice(20000.0);
		
		Product tablet = new Product();
		tablet.setName("Tablet");
		tablet.setPrice(30000.0);
		
		Sort sort = Sort.by("price").descending();
		//Tell Mockito to return products in descending price order
		when(productRepository.findAll(sort))
		.thenReturn(List.of(laptop, tablet, phone));
		
		//call the service method
		List<ProductResponse> response = productService.getProductsSortedByPrice();
		
		//Check the number of products
		assertEquals(3, response.size());
		
		//check the order of products
		assertEquals("Laptop", response.get(0).getName());
		assertEquals("Tablet", response.get(1).getName());
		assertEquals("Phone", response.get(2).getName());
		
		//Verify that the repository was called with descending order
		verify(productRepository).findAll(sort );
		
	}
	
	//test searchProducts
	@Test
	void saerchProducts_ShouldReturnMatchingProducts() {
		//create the page request
		Pageable pageable = PageRequest.of(0, 2);
		
		//create sample products
		Product laptop= new Product();
		laptop.setName("Laptop");
		laptop.setPrice(50000.0);
		
		Product laptopBag = new Product();
		laptopBag.setName("Laptop Bag");
		laptopBag.setPrice(2000.0);
		
		//create fake page containing matching products
		Page<Product> productPage = new PageImpl<>(List.of(laptop, laptopBag), pageable,2);
		
		//tell mockito what the repository should return
		when(productRepository.findByNameContainingIgnoreCase("laptop", pageable)).thenReturn(productPage);
		
		//call the real Service method
		Page<ProductResponse> response = productService.searchProducts("laptop", pageable);
		
		//check the results
		assertNotNull(response);
		assertEquals(2, response.getTotalElements());
		assertEquals(2, response.getContent().size());
		
		assertEquals("Laptop", response.getContent().get(0).getName());
		assertEquals("Laptop Bag", response.getContent().get(1).getName());
		
		//verify the repository call
		verify(productRepository).findByNameContainingIgnoreCase("laptop", pageable);
	}
	
	//test updateProduct
	@Test
	void updateProduct_WhenProductExists_ShouldUpdateProduct() {
		//create the existing product
		Product product = new Product();
		product.setName("Old Laptop");
		product.setPrice(40000.0);
		product.setDescription("Old description");
		product.setStock(5);
		
		//create the update request
		ProductRequest request = new ProductRequest();
		request.setName("New Laptop");
		request.setPrice(50000.0);
		request.setDescription("New Description");
		request.setStock(10);
		request.setCategoryId(null);
		
		//Tell Mockito that product ID 1 exists
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		
		//tell mockito that saving returns the updated product
		when(productRepository.save(product)).thenReturn(product);
		
		//call the service method
		ProductResponse response = productService.updateProduct(1L, request);
		
		//check the returned response
		assertNotNull(response);
		assertEquals("New Laptop", response.getName());
		assertEquals(50000.0, response.getPrice());
		assertEquals("New Description", response.getDescription());
		assertEquals(10, response.getStock());
		
		//verify repo operations
		verify(productRepository).findById(1L);
		verify(productRepository).save(product);
	}
	//test update when product is not found
	@Test
	void updateProduct_WhenProductDoseNotExist_ShouldTHrowException() {
		//create an update request
		ProductRequest request = new ProductRequest();
		request.setName("New Laptop");
		request.setPrice(50000.0);
		request.setDescription("New description");
		request.setStock(10);
		
		//Tell Mockito that product ID 999 does not exist
		when(productRepository.findById(999L)).thenReturn(Optional.empty());
		
		//check the expected exception is thrown
		assertThrows(ProductNotFoundException.class,()-> productService.updateProduct(999L, request));
		
		//Verify that the product lookup happened
		verify(productRepository, never()).save(any(Product.class));
	}
	
	@Test
	void deleteProduct_WhenProductExists_ShouldDeleteProduct() {
		//Create a sample product
		Product product = new Product();
		product.setName("Laptop");
		product.setPrice(50000.0);
		
		//Tell Mockito that product ID 1 exists
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		
		//call the delete method
		productService.deleteProduct(1L);
		
		//verify the product was searched for
		verify(productRepository).findById(1L);
		
		//verify the product was deleted
		verify(productRepository).deleteById(1L);
	}
	
	//test deletion when the product does not exist
	@Test
	void deleteProduct_WhenProductDoesNotExist_ShouldThrowException() {
		
		//Tell Mockito that product ID 999 does not exist
				when(productRepository.findById(999L)).thenReturn(Optional.empty());
		//check the expected exception is thrown
				assertThrows(ProductNotFoundException.class,()-> productService.deleteProduct(999L));	
		
		//Verify that the product lookup happened
				verify(productRepository).findById(999L);
		//verify no deletion attempted
				verify(productRepository, never()).deleteById(999L);
	}
	
	//test the missing-category scenario
	@Test
	void saveProduct_WhenCategoryDoesNotExist_ShouldThrowException() {

	    ProductRequest request = new ProductRequest();
	    request.setName("Laptop");
	    request.setPrice(50000.0);
	    request.setCategoryId(999L);

	    when(categoryRepository.findById(999L))
	            .thenReturn(Optional.empty());

	    assertThrows(CategoryNotFoundException.class,
	            () -> productService.saveProduct(request)
	    );

	    verify(categoryRepository).findById(999L);

	    verify(productRepository, org.mockito.Mockito.never())
	            .save(any(Product.class));
	}
	//test updating product category
	void updateProduct_WhenCategoryIdProvided_ShouldUpdateCategory() {
		//create the existing product
		Product product = new Product();
		product.setName("Laptop");
		product.setPrice(40000.0);
		product.setStock(5);
		
		//create category
		Category category=new Category();
		category.setName("Electronics");
		
		//create the update request
		ProductRequest request=new ProductRequest();
		request.setName("Gaming Laptop");
		request.setPrice(60000.0);
		request.setStock(10);
		request.setCategoryId(2L);
		
		//mock the existing product and requested category
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		
		when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
		
		when(productRepository.save(product)).thenReturn(product);
		
		//Call the service
		ProductResponse response = productService.updateProduct(1L, request);
		
		//verify the updated product
		assertEquals("Gaming Laptop", response.getName());
		assertEquals(60000.0, response.getPrice());
		assertEquals("Electronics", response.getCategory().getName());
		
		//verify the repo interactions
		verify(categoryRepository).findById(2L);
		verify(productRepository).save(product);
	}
	
	
	//test updating with a nonexistent category
	@Test
	void updateProduct_WhenCategoryDoesNotExist_ShouldThrowException() {
		//create the existing product
				Product product = new Product();
				product.setName("Laptop");
				product.setPrice(40000.0);
				product.setStock(5);
		
				//create the update request with invalid category id
				ProductRequest request=new ProductRequest();
				request.setName("Gaming Laptop");
				request.setPrice(60000.0);
				request.setStock(10);
				request.setCategoryId(9999L);
		
				//mock the existing product
				when(productRepository.findById(1L)).thenReturn(Optional.of(product));
				//mock the category lookup that finds nothing
				when(categoryRepository.findById(9999L)).thenReturn(Optional.empty());
				//check that the expected exception is thrown
				assertThrows(CategoryNotFoundException.class,()->productService.updateProduct(1L, request));
				//verify that the product was not saved
				verify(productRepository, never()).save(any(Product.class));
	}
}
