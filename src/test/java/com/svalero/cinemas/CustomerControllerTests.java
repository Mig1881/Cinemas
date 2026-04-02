package com.svalero.cinemas;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.svalero.cinemas.controller.CustomerController;
import com.svalero.cinemas.domain.Customer;
import com.svalero.cinemas.domain.CustomerV2;
import com.svalero.cinemas.domain.dto.CustomerInDto;
import com.svalero.cinemas.domain.dto.CustomerOutDto;
import com.svalero.cinemas.domain.dto.CustomerOutDtoV2;
import com.svalero.cinemas.exception.CustomerNotFoundException;
import com.svalero.cinemas.security.JwtUtils;
import com.svalero.cinemas.service.CustomerService;
import com.svalero.cinemas.service.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CustomerController.class, excludeAutoConfiguration = {SecurityAutoConfiguration.class})
@AutoConfigureMockMvc(addFilters = false)
public class CustomerControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private ModelMapper modelMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    // ===================================================================================
    //                                  TESTS VERSIÓN 1
    // ===================================================================================

    @Test
    public void testGetAllCustomersV1() throws Exception {
        List<CustomerOutDto> customersOutDto = List.of(
                new CustomerOutDto(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.of(1990, 1, 1), "juan@mail.com", true, false, false, false, true),
                new CustomerOutDto(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.of(1995, 5, 5), "maria@mail.com", false, true, true, false, false)
        );

        when(customerService.getAll(anyString(), anyString(), anyString())).thenReturn(customersOutDto);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/customers")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<CustomerOutDto> responseList = objectMapper.readValue(jsonResponse, new TypeReference<>(){});

        assertNotNull(responseList);
        assertEquals(2, responseList.size());
        assertEquals("Juan", responseList.getFirst().getName());
    }

    @Test
    public void testGetUserByIdV1() throws Exception {
        Long customerId = 1L;
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Carlos");
        customer.setSurname("Ruiz");
        customer.setMail("carlos@mail.com");
        customer.setAddress("Calle C");
        customer.setBirthDate(LocalDate.now());

        when(customerService.get(customerId)).thenReturn(customer);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/customers/{customerId}", customerId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    Customer response = objectMapper.readValue(json, Customer.class);
                    assertEquals("Carlos", response.getName());
                    assertEquals("carlos@mail.com", response.getMail());
                });
    }

    @Test
    public void testGetUserByIdNotFoundV1() throws Exception {
        Long customerId = 99L;
        when(customerService.get(customerId)).thenThrow(new CustomerNotFoundException("Customer not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/customers/{customerId}", customerId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetUserByAdV1() throws Exception {
        boolean admitsAd = true;
        List<CustomerOutDto> customers = List.of(
                new CustomerOutDto(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", true, false, false, false, true)
        );

        when(customerService.getAllAd(admitsAd)).thenReturn(customers);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/customers/admitsAdvertising/{admitsAdvertising}", admitsAd)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    List<CustomerOutDto> response = objectMapper.readValue(json, new TypeReference<>(){});
                    assertEquals(1, response.size());
                    assertEquals(true, response.getFirst().isAdmitsAdvertising());
                });
    }

    @Test
    public void testAddUserV1() throws Exception {
        CustomerInDto inputDto = new CustomerInDto("Laura", "Gomez", "Avenida Principal", LocalDate.of(2000, 1, 1), "laura@test.com", 0.0, 0.0, false, false, true, false, false);
        CustomerOutDto outputDto = new CustomerOutDto(1L, "Laura", "Gomez", "Avenida Principal", 0.0, 0.0, LocalDate.of(2000, 1, 1), "laura@test.com", false, false, true, false, false);

        when(customerService.add(any(CustomerInDto.class))).thenReturn(outputDto);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(result -> {
                    CustomerOutDto response = objectMapper.readValue(result.getResponse().getContentAsString(), CustomerOutDto.class);
                    assertNotNull(response.getId());
                    assertEquals("Laura", response.getName());
                });
    }

    @Test
    public void testAddUserBadRequestV1() throws Exception {
        CustomerInDto invalidDto = new CustomerInDto();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyUserV1() throws Exception {
        Long customerId = 1L;
        CustomerInDto inputDto = new CustomerInDto("Laura Editada", "Gomez", "Nueva Dirección", LocalDate.of(2000, 1, 1), "laura@test.com", 0.0, 0.0, false, false, false, false, false);
        CustomerOutDto outputDto = new CustomerOutDto(customerId, "Laura Editada", "Gomez", "Nueva Dirección", 0.0, 0.0, LocalDate.of(2000, 1, 1), "laura@test.com", false, false, false, false, false);

        when(customerService.modify(eq(customerId), any(CustomerInDto.class))).thenReturn(outputDto);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    CustomerOutDto response = objectMapper.readValue(result.getResponse().getContentAsString(), CustomerOutDto.class);
                    assertEquals("Laura Editada", response.getName());
                    assertEquals("Nueva Dirección", response.getAddress());
                });
    }

    @Test
    public void testModifyUserNotFoundV1() throws Exception {
        Long customerId = 99L;
        CustomerInDto inputDto = new CustomerInDto("Fantasma", "Casper", "Calle 0", LocalDate.now(), "ghost@mail.com", 0.0, 0.0, false, false, false, false, false);

        doThrow(new CustomerNotFoundException("Customer not found"))
                .when(customerService).modify(eq(customerId), any(CustomerInDto.class));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testModifyUserBadRequestV1() throws Exception {
        Long customerId = 1L;
        CustomerInDto invalidDto = new CustomerInDto();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteUserV1() throws Exception {
        Long customerId = 1L;
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/customers/{customerId}", customerId))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteUserNotFoundV1() throws Exception {
        Long customerId = 99L;
        doThrow(new CustomerNotFoundException("Customer not found")).when(customerService).delete(customerId);
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/customers/{customerId}", customerId))
                .andExpect(status().isNotFound());
    }


    // ===================================================================================
    //                                  TESTS VERSIÓN 2
    // ===================================================================================

    @Test
    public void testGetAllCustomersV2() throws Exception {
        List<CustomerOutDtoV2> customersOutDtoV2 = List.of(
                new CustomerOutDtoV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.of(1990, 1, 1), "juan@mail.com", true, false, false, false, true, LocalDate.now()),
                new CustomerOutDtoV2(2L, "Maria", "Lopez", "Calle B", 0.0, 0.0, LocalDate.of(1995, 5, 5), "maria@mail.com", false, true, true, false, false, LocalDate.now())
        );

        when(customerService.getAllV2(anyString(), anyString(), anyString())).thenReturn(customersOutDtoV2);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/api/v2/customers")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<CustomerOutDtoV2> responseList = objectMapper.readValue(jsonResponse, new TypeReference<>(){});

        assertNotNull(responseList);
        assertEquals(2, responseList.size());
        assertEquals("Juan", responseList.getFirst().getName());
        assertNotNull(responseList.getFirst().getRegistrationDate());
    }

    @Test
    public void testGetUserByIdV2() throws Exception {
        Long customerId = 1L;
        CustomerV2 customer = new CustomerV2();
        customer.setId(customerId);
        customer.setName("Carlos");
        customer.setSurname("Ruiz");
        customer.setMail("carlos@mail.com");
        customer.setAddress("Calle C");
        customer.setBirthDate(LocalDate.now());
        customer.setRegistrationDate(LocalDate.now());

        when(customerService.getV2(customerId)).thenReturn(customer);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v2/customers/{customerId}", customerId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    CustomerV2 response = objectMapper.readValue(json, CustomerV2.class);
                    assertEquals("Carlos", response.getName());
                    assertNotNull(response.getRegistrationDate());
                });
    }

    @Test
    public void testGetUserByIdNotFoundV2() throws Exception {
        Long customerId = 99L;
        when(customerService.getV2(customerId)).thenThrow(new CustomerNotFoundException("Customer not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v2/customers/{customerId}", customerId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetUserByAdV2() throws Exception {
        boolean admitsAd = true;
        List<CustomerOutDtoV2> customers = List.of(
                new CustomerOutDtoV2(1L, "Juan", "Perez", "Calle A", 0.0, 0.0, LocalDate.now(), "juan@mail.com", true, false, false, false, true, LocalDate.now())
        );

        when(customerService.getAllAdV2(admitsAd)).thenReturn(customers);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v2/customers/admitsAdvertising/{admitsAdvertising}", admitsAd)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    List<CustomerOutDtoV2> response = objectMapper.readValue(json, new TypeReference<>(){});
                    assertEquals(1, response.size());
                    assertEquals(true, response.getFirst().isAdmitsAdvertising());
                });
    }

    @Test
    public void testAddUserV2() throws Exception {
        CustomerInDto inputDto = new CustomerInDto("Laura", "Gomez", "Avenida Principal", LocalDate.of(2000, 1, 1), "laura@test.com", 0.0, 0.0, false, false, true, false, false);
        CustomerOutDtoV2 outputDto = new CustomerOutDtoV2(1L, "Laura", "Gomez", "Avenida Principal", 0.0, 0.0, LocalDate.of(2000, 1, 1), "laura@test.com", false, false, true, false, false, LocalDate.now());

        when(customerService.addV2(any(CustomerInDto.class))).thenReturn(outputDto);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v2/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(result -> {
                    CustomerOutDtoV2 response = objectMapper.readValue(result.getResponse().getContentAsString(), CustomerOutDtoV2.class);
                    assertNotNull(response.getId());
                    assertEquals("Laura", response.getName());
                    assertNotNull(response.getRegistrationDate());
                });
    }

    @Test
    public void testAddUserBadRequestV2() throws Exception {
        CustomerInDto invalidDto = new CustomerInDto();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v2/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testModifyUserV2() throws Exception {
        Long customerId = 1L;
        CustomerInDto inputDto = new CustomerInDto("Laura Editada", "Gomez", "Nueva Dirección", LocalDate.of(2000, 1, 1), "laura@test.com", 0.0, 0.0, false, false, false, false, false);
        CustomerOutDtoV2 outputDto = new CustomerOutDtoV2(customerId, "Laura Editada", "Gomez", "Nueva Dirección", 0.0, 0.0, LocalDate.of(2000, 1, 1), "laura@test.com", false, false, false, false, false, LocalDate.now());

        when(customerService.modifyV2(eq(customerId), any(CustomerInDto.class))).thenReturn(outputDto);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v2/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    CustomerOutDtoV2 response = objectMapper.readValue(result.getResponse().getContentAsString(), CustomerOutDtoV2.class);
                    assertEquals("Laura Editada", response.getName());
                    assertEquals("Nueva Dirección", response.getAddress());
                });
    }

    @Test
    public void testModifyUserNotFoundV2() throws Exception {
        Long customerId = 99L;
        CustomerInDto inputDto = new CustomerInDto("Fantasma", "Casper", "Calle 0", LocalDate.now(), "ghost@mail.com", 0.0, 0.0, false, false, false, false, false);

        doThrow(new CustomerNotFoundException("Customer not found"))
                .when(customerService).modifyV2(eq(customerId), any(CustomerInDto.class));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v2/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testModifyUserBadRequestV2() throws Exception {
        Long customerId = 1L;
        CustomerInDto invalidDto = new CustomerInDto();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v2/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteUserV2() throws Exception {
        Long customerId = 1L;
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v2/customers/{customerId}", customerId))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteUserNotFoundV2() throws Exception {
        Long customerId = 99L;
        doThrow(new CustomerNotFoundException("Customer not found")).when(customerService).deleteV2(customerId);
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v2/customers/{customerId}", customerId))
                .andExpect(status().isNotFound());
    }
}