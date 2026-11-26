package com.example.smart_ecommerce;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import com.example.smart_ecommerce.dto.UserResponse;
import com.example.smart_ecommerce.entity.User;
import com.example.smart_ecommerce.exception.UserNotFoundException;
import com.example.smart_ecommerce.repository.UserRepository;
import com.example.smart_ecommerce.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	@Mock
	private UserRepository userRepository;
	
	@InjectMocks
	private UserService userService;
	
	@Test
	void createUser_ShouldReturnUserResponse() {
		
			User user=new User();
			user.setName("Test User");
			user.setEmail("test@example.com");
			
			when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
			when(userRepository.save(any(User.class))).thenAnswer(invocation->{
			User savedUser = invocation.getArgument(0);
			savedUser.setId(1L);
			return savedUser;
		});
			
			UserResponse response = userService.createUser(user);
			
			assertNotNull(response);
			assertEquals(1L, response.getId());
			assertEquals("Test User", response.getName());
			assertEquals("test@example.com", response.getEmail());
			
			verify(userRepository).existsByEmail("test@example.com");
			verify(userRepository).save(any(User.class));
	}
	
	@Test
	void getUserById_WhenUserExists_ShouldReturnUserResponse() {

	    User user = new User();//creates a fake user object
	    user.setId(1L);
	    user.setName("Ram");
	    user.setEmail("ram@gmail.com");

	    when(userRepository.findById(1L))//tells mockito what to return
	        .thenReturn(Optional.of(user));//pretends that the user exists

	    UserResponse response = userService.getUserById(1L);//calls actual service method

	    assertNotNull(response);//checks the response is not null
	    assertEquals(1L, response.getId());//checks the expected and actual values
	    assertEquals("Ram", response.getName());
	    assertEquals("ram@gmail.com", response.getEmail());

	    verify(userRepository).findById(1L);//checks the repository method was called
	}
	
	@Test
	void getUserById_WhenUserDoesNotExist_ShouldThrowException() {

	    when(userRepository.findById(2L))
	        .thenReturn(Optional.empty());//repository found no user

	    assertThrows(UserNotFoundException.class, () -> {
	        userService.getUserById(2L);
	    });//throws UserNotFoundException

	    verify(userRepository).findById(2L);
	}
	
	@Test
	void getAllUsers_ShouldReturnAllUsers() {
		
		//creating 2 fake users
	    User user1 = new User();
	    user1.setId(1L);
	    user1.setName("Ram");
	    user1.setEmail("ram@gmail.com");

	    User user2 = new User();
	    user2.setId(2L);
	    user2.setName("Krishna");
	    user2.setEmail("krishna@gmail.com");

	    when(userRepository.findAll())
	        .thenReturn(Arrays.asList(user1, user2));//returns the 2 fake users

	    List<UserResponse> responses = userService.getAllUsers();

	    assertNotNull(responses);
	    assertEquals(2, responses.size());//checks the 2 users were returned

	    assertEquals("Ram", responses.get(0).getName());//checks whether the first user name is correct
	    assertEquals("Krishna", responses.get(1).getName());

	    verify(userRepository).findAll();
	}
	
	@Test
	void getAllUsers_WhenNoUsersExist_ShouldReturnEmptyList() {

	    when(userRepository.findAll())
	        .thenReturn(Collections.emptyList());//pretends the database has zero users

	    List<UserResponse> responses = userService.getAllUsers();

	    assertNotNull(responses);//checks returned list is not null
	    assertTrue(responses.isEmpty());//checks the list contains zero elements

	    verify(userRepository).findAll();
	}
	
	@Test
	void updateUser_WhenUserExists_ShouldUpdateUser() {

	    User existingUser = new User();
	    existingUser.setId(1L);
	    existingUser.setName("Ram");
	    existingUser.setEmail("ram@gmail.com");
	    existingUser.setPassword("old123");

	    User updatedUser = new User();
	    updatedUser.setName("Rama");
	    updatedUser.setEmail("rama@gmail.com");
	    updatedUser.setPassword("new123");

	    when(userRepository.findById(1L))
	        .thenReturn(Optional.of(existingUser));

	    when(userRepository.save(any(User.class)))//tells mockito to accept any user object passed to save.
	        .thenAnswer(invocation -> invocation.getArgument(0));//tells mockito to return the same object that was passed to save.

	    UserResponse response = userService.updateUser(1L, updatedUser);

	    assertNotNull(response);
	    assertEquals(1L, response.getId());
	    assertEquals("Rama", response.getName());
	    assertEquals("rama@gmail.com", response.getEmail());

	    verify(userRepository).findById(1L);
	    verify(userRepository).save(any(User.class));
	}
	
	@Test
	void updateUser_WhenUserDoesNotExist_ShouldThrowException() {

	    User updatedUser = new User();
	    updatedUser.setName("Rama");
	    updatedUser.setEmail("rama@gmail.com");
	    updatedUser.setPassword("new123");

	    when(userRepository.findById(5L))
	        .thenReturn(Optional.empty());

	    assertThrows(UserNotFoundException.class, () -> {
	        userService.updateUser(5L, updatedUser);
	    });

	    verify(userRepository).findById(5L);

	    verify(userRepository, never()).save(any(User.class));//checks that save was never called.
	}
	@Test
	void deleteUser_WhenUserExists_ShouldDeleteUser() {

	    User user = new User();//create a fake user
	    user.setId(1L);
	    user.setName("Ram");
	    user.setEmail("ram@gmail.com");

	    when(userRepository.findById(1L))//mockito pretends that user exists
	        .thenReturn(Optional.of(user));

	    userService.deleteUser(1L);//calls the service method

	    verify(userRepository).findById(1L);
	    verify(userRepository).delete(user);//checks whether the repo received the delete request
	}
	@Test
	void deleteUser_WhenUserDoesNotExist_ShouldThrowException() {

	    when(userRepository.findById(5L))
	        .thenReturn(Optional.empty());

	    assertThrows(UserNotFoundException.class, () -> {
	        userService.deleteUser(5L);
	    });

	    verify(userRepository).findById(5L);

	    verify(userRepository, never()).delete(any(User.class));//verifies that the deletion never happens when user not found
	}
}
