package com.svalero.cinemas;

import com.svalero.cinemas.domain.Customer;
import com.svalero.cinemas.domain.CustomerV2;
import com.svalero.cinemas.domain.dto.CustomerInDto;
import com.svalero.cinemas.domain.dto.CustomerOutDto;
import com.svalero.cinemas.domain.dto.CustomerOutDtoV2;
import com.svalero.cinemas.exception.CustomerNotFoundException;
import com.svalero.cinemas.repository.CustomerRepository;
import com.svalero.cinemas.repository.CustomerRepositoryV2;
import com.svalero.cinemas.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTests {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerRepositoryV2 customerRepositoryV2;

    @Mock
    private ModelMapper modelMapper;


    // ===================================================================================
    //                                  TESTS VERSIÓN 1
    // ===================================================================================

    @Test
    public void testGetAll_NoFiltersV1() {
        List<Customer> mockCustomers = List.of(
                new Customer(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, null),
                new Customer(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.now(), "maria@mail.com", true, false, false, false, false, null)
        );
        List<CustomerOutDto> mockOutDtos = List.of(
                new CustomerOutDto(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false),
                new CustomerOutDto(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.now(), "maria@mail.com", true, false, false, false, false)
        );

        when(customerRepository.findAll()).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDto>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDto> result = customerService.getAll("", "", "");

        assertEquals(2, result.size());
        assertEquals("Juan", result.get(0).getName());
        verify(customerRepository, times(1)).findAll();
        verify(customerRepository, times(0)).findByName(anyString());
    }

    @Test
    public void testGetAll_FilterByNameV1() {
        List<Customer> mockCustomers = List.of(
                new Customer(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, null)
        );
        List<CustomerOutDto> mockOutDtos = List.of(
                new CustomerOutDto(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false)
        );

        when(customerRepository.findByName("Juan")).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDto>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDto> result = customerService.getAll("Juan", "", "");

        assertEquals(1, result.size());
        verify(customerRepository, times(1)).findByName("Juan");
        verify(customerRepository, times(0)).findAll();
    }

    @Test
    public void testGet_SuccessV1() throws CustomerNotFoundException {
        Long id = 1L;
        Customer mockCustomer = new Customer(id, "Ana", "Ruiz", "Calle C", 0.0, 0.0, LocalDate.now(), "ana@mail.com", false, false, false, false, false, null);

        when(customerRepository.findById(id)).thenReturn(Optional.of(mockCustomer));

        Customer result = customerService.get(id);

        assertNotNull(result);
        assertEquals("Ana", result.getName());
        verify(customerRepository, times(1)).findById(id);
    }

    @Test
    public void testGet_NotFoundV1() {
        Long id = 99L;
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.get(id));
    }

    @Test
    public void testGetAllAdV1() {
        boolean admitsAd = true;
        List<Customer> mockCustomers = List.of(new Customer());
        List<CustomerOutDto> mockOutDtos = List.of(new CustomerOutDto());

        when(customerRepository.findAllUsersByAdmitsAdvertising(admitsAd)).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDto>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDto> result = customerService.getAllAd(admitsAd);

        assertEquals(1, result.size());
        verify(customerRepository, times(1)).findAllUsersByAdmitsAdvertising(admitsAd);
    }

    @Test
    public void testAdd_SuccessV1() {
        CustomerInDto inDto = new CustomerInDto("Luis", "Gomez", "Avda 1", LocalDate.now(), "luis@mail.com", 0.0, 0.0, true, false, false, false, false);
        Customer customerEntity = new Customer();
        customerEntity.setName("Luis");

        Customer savedCustomer = new Customer();
        savedCustomer.setId(1L);
        savedCustomer.setName("Luis");

        CustomerOutDto outDto = new CustomerOutDto();
        outDto.setId(1L);
        outDto.setName("Luis");

        when(modelMapper.map(inDto, Customer.class)).thenReturn(customerEntity);
        when(customerRepository.save(customerEntity)).thenReturn(savedCustomer);
        when(modelMapper.map(savedCustomer, CustomerOutDto.class)).thenReturn(outDto);

        CustomerOutDto result = customerService.add(inDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Luis", result.getName());
        verify(customerRepository, times(1)).save(customerEntity);
    }

    @Test
    public void testModify_SuccessV1() throws CustomerNotFoundException {
        Long id = 1L;
        CustomerInDto inDto = new CustomerInDto("Luis Modificado", "Gomez", "Avda 2", LocalDate.now(), "luis@mail.com", 0.0, 0.0, true, false, false, false, false);

        Customer existingCustomer = new Customer();
        existingCustomer.setId(id);
        existingCustomer.setName("Luis Antiguo");

        CustomerOutDto outDto = new CustomerOutDto();
        outDto.setId(id);
        outDto.setName("Luis Modificado");

        when(customerRepository.findById(id)).thenReturn(Optional.of(existingCustomer));
        doNothing().when(modelMapper).map(inDto, existingCustomer);
        when(customerRepository.save(existingCustomer)).thenReturn(existingCustomer);
        when(modelMapper.map(existingCustomer, CustomerOutDto.class)).thenReturn(outDto);

        CustomerOutDto result = customerService.modify(id, inDto);

        assertEquals("Luis Modificado", result.getName());
        verify(customerRepository, times(1)).findById(id);
        verify(customerRepository, times(1)).save(existingCustomer);
    }

    @Test
    public void testModify_NotFoundV1() {
        Long id = 99L;
        CustomerInDto inDto = new CustomerInDto();

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.modify(id, inDto));
        verify(customerRepository, times(0)).save(any());
    }

    @Test
    public void testDelete_SuccessV1() throws CustomerNotFoundException {
        Long id = 1L;
        Customer customer = new Customer();
        customer.setId(id);

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        customerService.delete(id);

        verify(customerRepository, times(1)).findById(id);
        verify(customerRepository, times(1)).delete(customer);
    }

    @Test
    public void testDelete_NotFoundV1() {
        Long id = 99L;
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.delete(id));
        verify(customerRepository, times(0)).delete(any());
    }

    // ===================================================================================
    //                                  TESTS VERSIÓN 2
    // ===================================================================================

    @Test
    public void testGetAll_NoFiltersV2() {
        List<CustomerV2> mockCustomers = List.of(
                new CustomerV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, LocalDate.now(), null),
                new CustomerV2(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.now(), "maria@mail.com", true, false, false, false, false, LocalDate.now(), null)
        );
        List<CustomerOutDtoV2> mockOutDtos = List.of(
                new CustomerOutDtoV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, LocalDate.now()),
                new CustomerOutDtoV2(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.now(), "maria@mail.com", true, false, false, false, false, LocalDate.now())
        );

        when(customerRepositoryV2.findAll()).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDtoV2>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDtoV2> result = customerService.getAllV2("", "", "");

        assertEquals(2, result.size());
        assertEquals("Juan", result.get(0).getName());
        verify(customerRepositoryV2, times(1)).findAll();
        verify(customerRepositoryV2, times(0)).findByName(anyString());
    }

    @Test
    public void testGetAll_FilterByNameV2() {
        List<CustomerV2> mockCustomers = List.of(
                new CustomerV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, LocalDate.now(), null)
        );
        List<CustomerOutDtoV2> mockOutDtos = List.of(
                new CustomerOutDtoV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", false, false, false, false, false, LocalDate.now())
        );

        when(customerRepositoryV2.findByName("Juan")).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDtoV2>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDtoV2> result = customerService.getAllV2("Juan", "", "");

        assertEquals(1, result.size());
        verify(customerRepositoryV2, times(1)).findByName("Juan");
        verify(customerRepositoryV2, times(0)).findAll();
    }

    @Test
    public void testGet_SuccessV2() throws CustomerNotFoundException {
        Long id = 1L;
        CustomerV2 mockCustomer = new CustomerV2(id, "Ana", "Ruiz", "Calle C", 0.0, 0.0, LocalDate.now(), "ana@mail.com", false, false, false, false, false, LocalDate.now(), null);

        when(customerRepositoryV2.findById(id)).thenReturn(Optional.of(mockCustomer));

        CustomerV2 result = customerService.getV2(id);

        assertNotNull(result);
        assertEquals("Ana", result.getName());
        verify(customerRepositoryV2, times(1)).findById(id);
    }

    @Test
    public void testGet_NotFoundV2() {
        Long id = 99L;
        when(customerRepositoryV2.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.getV2(id));
    }

    @Test
    public void testGetAllAdV2() {
        boolean admitsAd = true;
        List<CustomerV2> mockCustomers = List.of(new CustomerV2());
        List<CustomerOutDtoV2> mockOutDtos = List.of(new CustomerOutDtoV2());

        when(customerRepositoryV2.findAllUsersByAdmitsAdvertising(admitsAd)).thenReturn(mockCustomers);
        when(modelMapper.map(mockCustomers, new TypeToken<List<CustomerOutDtoV2>>() {}.getType())).thenReturn(mockOutDtos);

        List<CustomerOutDtoV2> result = customerService.getAllAdV2(admitsAd);

        assertEquals(1, result.size());
        verify(customerRepositoryV2, times(1)).findAllUsersByAdmitsAdvertising(admitsAd);
    }

    @Test
    public void testAdd_SuccessV2() {
        CustomerInDto inDto = new CustomerInDto("Luis", "Gomez", "Avda 1", LocalDate.now(), "luis@mail.com", 0.0, 0.0, true, false, false, false, false);
        CustomerV2 customerEntity = new CustomerV2();
        customerEntity.setName("Luis");

        CustomerV2 savedCustomer = new CustomerV2();
        savedCustomer.setId(1L);
        savedCustomer.setName("Luis");
        savedCustomer.setRegistrationDate(LocalDate.now());

        CustomerOutDtoV2 outDto = new CustomerOutDtoV2();
        outDto.setId(1L);
        outDto.setName("Luis");
        outDto.setRegistrationDate(LocalDate.now());

        when(modelMapper.map(inDto, CustomerV2.class)).thenReturn(customerEntity);
        when(customerRepositoryV2.save(customerEntity)).thenReturn(savedCustomer);
        when(modelMapper.map(savedCustomer, CustomerOutDtoV2.class)).thenReturn(outDto);

        CustomerOutDtoV2 result = customerService.addV2(inDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Luis", result.getName());
        assertNotNull(customerEntity.getRegistrationDate());
        verify(customerRepositoryV2, times(1)).save(customerEntity);
    }

    @Test
    public void testModify_SuccessV2() throws CustomerNotFoundException {
        Long id = 1L;
        LocalDate oldDate = LocalDate.of(2020, 5, 10);
        CustomerInDto inDto = new CustomerInDto("Luis Modificado", "Gomez", "Avda 2", LocalDate.now(), "luis@mail.com", 0.0, 0.0, true, false, false, false, false);

        CustomerV2 existingCustomer = new CustomerV2();
        existingCustomer.setId(id);
        existingCustomer.setName("Luis Antiguo");
        existingCustomer.setRegistrationDate(oldDate);

        CustomerOutDtoV2 outDto = new CustomerOutDtoV2();
        outDto.setId(id);
        outDto.setName("Luis Modificado");
        outDto.setRegistrationDate(oldDate);

        when(customerRepositoryV2.findById(id)).thenReturn(Optional.of(existingCustomer));
        doNothing().when(modelMapper).map(inDto, existingCustomer);
        when(customerRepositoryV2.save(existingCustomer)).thenReturn(existingCustomer);
        when(modelMapper.map(existingCustomer, CustomerOutDtoV2.class)).thenReturn(outDto);

        CustomerOutDtoV2 result = customerService.modifyV2(id, inDto);

        assertEquals("Luis Modificado", result.getName());
        assertEquals(oldDate, existingCustomer.getRegistrationDate()); // La fecha sobrevive
        verify(customerRepositoryV2, times(1)).findById(id);
        verify(customerRepositoryV2, times(1)).save(existingCustomer);
    }

    @Test
    public void testModify_NotFoundV2() {
        Long id = 99L;
        CustomerInDto inDto = new CustomerInDto();

        when(customerRepositoryV2.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.modifyV2(id, inDto));
        verify(customerRepositoryV2, times(0)).save(any());
    }

    @Test
    public void testDelete_SuccessV2() throws CustomerNotFoundException {
        Long id = 1L;
        CustomerV2 customer = new CustomerV2();
        customer.setId(id);

        when(customerRepositoryV2.findById(id)).thenReturn(Optional.of(customer));

        customerService.deleteV2(id);

        verify(customerRepositoryV2, times(1)).findById(id);
        verify(customerRepositoryV2, times(1)).delete(customer);
    }

    @Test
    public void testDelete_NotFoundV2() {
        Long id = 99L;
        when(customerRepositoryV2.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.deleteV2(id));
        verify(customerRepositoryV2, times(0)).delete(any());
    }
}