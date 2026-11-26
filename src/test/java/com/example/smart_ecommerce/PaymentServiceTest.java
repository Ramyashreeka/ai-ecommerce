package com.example.smart_ecommerce;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.smart_ecommerce.entity.Payment;
import com.example.smart_ecommerce.exception.OrderNotFoundException;
import com.example.smart_ecommerce.exception.PaymentAlreadyExistsException;
import com.example.smart_ecommerce.exception.PaymentNotFoundException;

import com.example.smart_ecommerce.dto.PaymentResponse;
import com.example.smart_ecommerce.entity.Order;
import com.example.smart_ecommerce.repository.OrderRepository;
import com.example.smart_ecommerce.repository.PaymentRepository;
import com.example.smart_ecommerce.service.PaymentService;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

	@Mock
	private PaymentRepository paymentRepository;
	
	@Mock
	private OrderRepository orderRepository;
	
	@InjectMocks
	private PaymentService paymentService;
	
	@Test
	void createPayment_ShouldReturenPendingPayment() {
		Order order = new Order();
		order.setId(2L);
		order.setTotalAmount(1500.0);
	when(paymentRepository.findByOrder_Id(2L)).thenReturn(Optional.empty());

	when(orderRepository.findById(2L)).thenReturn(Optional.of(order));
	
	when(paymentRepository.save(org.mockito.ArgumentMatchers.<Payment>any()))
	.thenAnswer(invocation -> {
		Payment savedPayment = invocation.getArgument(0);
		savedPayment.setId(1L);
		return savedPayment;
	});
	
	PaymentResponse response = paymentService.createPayment(2L, "UPI");
	
	assertNotNull(response);
	assertEquals(1L, response.getId());
	assertEquals(2L, response.getOrderId());
	assertEquals(1500.0, response.getAmount());
	assertEquals("UPI", response.getPaymentMethod());
	assertEquals("PENDING", response.getStatus());
	}	
	
	@Test
	void craetePayment_WhenPaymentAlreadyExists_ShouldThrowException() {
		Payment existingPayment = new Payment();
		when(paymentRepository.findByOrder_Id(2L)).thenReturn(Optional.of(existingPayment));
		
		assertThrows(PaymentAlreadyExistsException.class,()-> paymentService.createPayment(2L, "UPI"));
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());
	}

// when an order does not exist
	@Test
	void createPayment_WhenOrderDoesNotExist_ShouldThrowException() {
		//Simulate that no paymnet exists for order 9999
		when(paymentRepository.findByOrder_Id(9999L)).thenReturn(Optional.empty());
		//Simulate that order 9999 cannot be found
		when(orderRepository.findById(9999L)).thenReturn(Optional.empty());
		//Check that the service throws OrderNotFoundException
		assertThrows(OrderNotFoundException.class,()->paymentService.createPayment(9999L, "UPI"));
		//Check that no payment was saved
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());
	}
	
	//testing payment method validation
	@Test
	void createPayment_WhenPaymentMethodIsBlank_ShouldThrowException() {
		assertThrows(IllegalArgumentException.class,()->paymentService.createPayment(2L, " "));
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());
	}
	
	//testing invalid payment status
	@Test
	void updatePaymentStatus_WhenStatusIsInvalid_ShouldThrowException() {
		assertThrows(IllegalArgumentException.class,()->paymentService.updatePaymentStatus(1L, "Hello"));
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());
	}
	
	//test to retrive a payment by ID
	@Test
	void getPaymentById_WhenPaymentExists_ShouldReturnPayment() {
		//1. create sample data
		Order order = new Order();
		order.setId(2L);
		Payment payment=new Payment();
		payment.setId(1L);
		payment.setOrder(order);
		payment.setAmount(1500.0);
		payment.setPaymentMethod("UPI");
		payment.setStatus("PENDING");
		
		//2. Tell mockito what to return
		when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
		//3. call the real service method
		PaymentResponse response = paymentService.getPaymentById(1L);
		assertNotNull(response);
		//4. compare expected value with the actual value returned by the service
		assertEquals(1L, response.getId());
		assertEquals(2L, response.getOrderId());
		assertEquals(1500.0, response.getAmount());
		assertEquals("UPI", response.getPaymentMethod());
		assertEquals("PENDING", response.getStatus());
		//5. verify the repository call
		verify(paymentRepository).findById(1L);
	}
	
	//test for payment does not exist
	@Test
	void getPaymnetById_WhenPaymnetDoesNotExist_ShouldThrowException() {
		when(paymentRepository.findById(9999L)).thenReturn(Optional.empty());
		//checks that the service throws the expected exception
		assertThrows(PaymentNotFoundException.class,()->paymentService.getPaymentById(9999L));
		//confirms that the service asked the repository to find that payment
		verify(paymentRepository).findById(9999L);
	}
	
	//test retrieving a payment by order ID
	@Test
	void getPaymentByOrderId_WhenPaymentExists_ShouldReturnPayment() {
		Order order=new Order();
		order.setId(2L);
		Payment payment=new Payment();
		payment.setId(1L);
		payment.setOrder(order);
		payment.setAmount(1500.0);
		payment.setPaymentMethod("UPI");
		payment.setStatus("PENDING");
		
		when(paymentRepository.findByOrder_Id(2L)).thenReturn(Optional.of(payment));
		PaymentResponse response = paymentService.getPaymentByOrderId(2L);
		assertNotNull(response);//checks that a response was returned
		assertEquals(1L, response.getId());
		assertEquals(2L, response.getOrderId());
		assertEquals(1500.0,response.getAmount());
		assertEquals("UPI", response.getPaymentMethod());
		assertEquals("PENDING", response.getStatus());
		
		verify(paymentRepository).findByOrder_Id(2L);
	}
	
	//test when no payment exists for an order
	@Test
	void getPaymentByOrderId_WhenPaymentDoesNotExist_ShouldThrowException(){
		when(paymentRepository.findByOrder_Id(9999L)).thenReturn(Optional.empty());
		//checks that the service throws the expected exception
		assertThrows(PaymentNotFoundException.class,()->paymentService.getPaymentByOrderId(9999L));
		//confirms that the service asked the repository to find that payment
		verify(paymentRepository).findByOrder_Id(9999L);
	}
	
	//test retrieving all payments
	@Test
	void getAllPayments_ShouldReturnAllPAyments() {
		Order order=new Order();
		order.setId(2L);
		Payment payment1=new Payment();
		payment1.setId(1L);
		payment1.setOrder(order);
		payment1.setAmount(1500.0);
		payment1.setPaymentMethod("UPI");
		payment1.setStatus("PENDING");
		
		Payment payment2=new Payment();
		payment2.setId(2L);
		payment2.setOrder(order);
		payment2.setAmount(2000.0);
		payment2.setPaymentMethod("CARD");
		payment2.setStatus("SUCCESS");
		
		
		when(paymentRepository.findAll()).thenReturn(List.of(payment1, payment2));
		List<PaymentResponse> responses = paymentService.getAllPayments();
		assertNotNull(responses);
		assertEquals(2, responses.size());
		assertEquals(1L, responses.get(0).getId());
		assertEquals("PENDING", responses.get(0).getStatus());
		
		assertEquals(2L,responses.get(1).getId());
		assertEquals("SUCCESS", responses.get(1).getStatus());
		
		verify(paymentRepository).findAll();
	}
	
	//test for updating a payment status successfully
	@Test
	void updatePaymentStatus_WhenStatusIsValid_ShouldUpdatePayment() {
		Order order=new Order();
		order.setId(2L);
		Payment payment=new Payment();
		payment.setId(1L);
		payment.setOrder(order);
		payment.setAmount(1500.0);
		payment.setPaymentMethod("UPI");
		payment.setStatus("PENDING");//creates starting state of the payment
		
		when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));//fake repository returns the payment
		when(paymentRepository.save(org.mockito.ArgumentMatchers.<Payment>any())).thenAnswer(invocation-> invocation.getArgument(0));
		
		PaymentResponse response = paymentService.updatePaymentStatus(1L, "SUCCESS");//calls real service method
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("SUCCESS", response.getStatus());//checks that the new status appears in the response
		
		verify(paymentRepository).findById(1L);
		verify(paymentRepository).save(payment);//checks that the updated payment sent to the repository to be saved
	}
	
	//test updating a payment that does not exist
	@Test
	void updatePAymentStatus_WhenPAymentDoesNotExist_ShouldThrowException() {
		when(paymentRepository.findById(9999L)).thenReturn(Optional.empty());//sample id
		assertThrows(PaymentNotFoundException.class,()-> paymentService.updatePaymentStatus(9999L, "SUCCESS"));//checks exception is thrown
		verify(paymentRepository).findById(9999L);
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());//confirms that the service does not save anything when the payment does not exist
	}
	
	//test a null payment status
	@Test
	void updatePaymentStatus_WhenStatusIsNull_ShouldThrowException() {
		assertThrows(IllegalArgumentException.class,()->paymentService.updatePaymentStatus(1L, null));
		verify(paymentRepository, never()).findById(1L);
		verify(paymentRepository, never()).save(org.mockito.ArgumentMatchers.<Payment>any());
	}
	
	//test retrieving all payments when none exist
	@Test
	void getAllPayments_WhenNotPaymentExist_ShouldReturnEmptyList() {
		when(paymentRepository.findAll()).thenReturn(List.of());//creates an empty list for no payment exist and configures the mock repo to return that empty list
		List<PaymentResponse> responses = paymentService.getAllPayments();//calls the actual service method
		assertNotNull(responses);//checks the method returns a list 
		assertEquals(0, responses.size());//verifies the list contains zero payments
		verify(paymentRepository).findAll();//confirms the repository was queried
	}
	
	
}