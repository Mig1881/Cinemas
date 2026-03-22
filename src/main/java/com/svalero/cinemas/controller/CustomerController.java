package com.svalero.cinemas.controller;

import com.svalero.cinemas.domain.Customer;
import com.svalero.cinemas.domain.CustomerV2;
import com.svalero.cinemas.domain.dto.CustomerInDto;
import com.svalero.cinemas.domain.dto.CustomerOutDto;
import com.svalero.cinemas.domain.dto.CustomerOutDtoV2;
import com.svalero.cinemas.domain.dto.ErrorResponse;
import com.svalero.cinemas.exception.CustomerNotFoundException;
import com.svalero.cinemas.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api") // Cambio la ruta base para alojar las versiones
@RequiredArgsConstructor
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    private final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    //               VERSIÓN 1 (DEPRECATED)
    @Deprecated
    @GetMapping("/v1/customers")
    public ResponseEntity<List<CustomerOutDto>> getAllV1(@RequestParam(value = "name", defaultValue = "") String name,
                                                         @RequestParam(value = "address", defaultValue = "") String address,
                                                         @RequestParam(value = "mail", defaultValue ="") String mail) {
        logger.info("Begin Get all Customers V1");
        List<CustomerOutDto> customers = customerService.getAll(name, address, mail);
        logger.info("End all customers V1");
        return new ResponseEntity<>(customers, HttpStatus.OK);
    }

    @Deprecated
    @GetMapping("/v1/customers/{customerId}")
    public ResponseEntity<Customer> getUserByIdV1(@PathVariable Long customerId) throws CustomerNotFoundException {
        logger.info("Fetching customer V1 with id: {}", customerId);
        Customer customer = customerService.get(customerId);
        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    @Deprecated
    @GetMapping("/v1/customers/admitsAdvertising/{admitsAdvertising}")
    public ResponseEntity<List<CustomerOutDto>> getUserByAdV1(@PathVariable boolean admitsAdvertising) {
        logger.info("Begin Get List of customer with ad V1");
        List<CustomerOutDto> customers = customerService.getAllAd(admitsAdvertising);
        return new ResponseEntity<>(customers, HttpStatus.OK);
    }

    @Deprecated
    @PostMapping("/v1/customers")
    public ResponseEntity<CustomerOutDto> addUserV1(@Valid @RequestBody CustomerInDto customerInDto) {
        logger.info("Adding new customer V1");
        CustomerOutDto addUser = customerService.add(customerInDto);
        return new ResponseEntity<>(addUser, HttpStatus.CREATED);
    }

    @Deprecated
    @PutMapping("/v1/customers/{customerId}")
    public ResponseEntity<CustomerOutDto> modifyUserV1(@PathVariable long customerId, @Valid @RequestBody CustomerInDto customer) throws CustomerNotFoundException {
        logger.info("Begin Modify customer V1");
        CustomerOutDto modifiedUser = customerService.modify(customerId, customer);
        return ResponseEntity.ok(modifiedUser);
    }

    @Deprecated
    @PatchMapping("/v1/customers/{customerId}")
    public ResponseEntity<CustomerOutDto> modifyUserPartialV1(@PathVariable long customerId, @RequestBody Map<String, Object> updates) throws CustomerNotFoundException {
        logger.info("Begin ModifyCustomerPartial V1");
        CustomerOutDto modifiedUser = customerService.modifyPartial(customerId, updates);
        return ResponseEntity.ok(modifiedUser);
    }

    @Deprecated
    @DeleteMapping("/v1/customers/{customerId}")
    public ResponseEntity<Void> deleteUserV1(@PathVariable long customerId) throws CustomerNotFoundException {
        logger.info("Deleting user V1 with id: {}", customerId);
        customerService.delete(customerId);
        return ResponseEntity.noContent().build();
    }


    // ==========================================
    //               VERSIÓN 2
    // ==========================================

    @GetMapping("/v2/customers")
    public ResponseEntity<List<CustomerOutDtoV2>> getAllV2(@RequestParam(value = "name", defaultValue = "") String name,
                                                              @RequestParam(value = "address", defaultValue = "") String address,
                                                              @RequestParam(value = "mail", defaultValue ="") String mail) {
        logger.info("Begin Get all Customers V2");
        List<CustomerOutDtoV2> customers = customerService.getAllV2(name, address, mail);
        logger.info("End all customers V2");
        return new ResponseEntity<>(customers, HttpStatus.OK);
    }

    @GetMapping("/v2/customers/{customerId}")
    public ResponseEntity<CustomerV2> getUserByIdV2(@PathVariable Long customerId) throws CustomerNotFoundException {
        logger.info("Fetching customer V2 with id: {}", customerId);
        CustomerV2 customer = customerService.getV2(customerId);
        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    @GetMapping("/v2/customers/admitsAdvertising/{admitsAdvertising}")
    public ResponseEntity<List<CustomerOutDtoV2>> getUserByAdV2(@PathVariable boolean admitsAdvertising) {
        logger.info("Begin Get List of customer with ad V2");
        List<CustomerOutDtoV2> customers = customerService.getAllAdV2(admitsAdvertising);
        return new ResponseEntity<>(customers, HttpStatus.OK);
    }

    @PostMapping("/v2/customers")
    public ResponseEntity<CustomerOutDtoV2> addUserV2(@Valid @RequestBody CustomerInDto customerInDto) {
        logger.info("Adding new customer V2");
        CustomerOutDtoV2 addUser = customerService.addV2(customerInDto);
        return new ResponseEntity<>(addUser, HttpStatus.CREATED);
    }

    @PutMapping("/v2/customers/{customerId}")
    public ResponseEntity<CustomerOutDtoV2> modifyUserV2(@PathVariable long customerId, @Valid @RequestBody CustomerInDto customer) throws CustomerNotFoundException {
        logger.info("Begin Modify customer V2");
        CustomerOutDtoV2 modifiedUser = customerService.modifyV2(customerId, customer);
        return ResponseEntity.ok(modifiedUser);
    }

    @PatchMapping("/v2/customers/{customerId}")
    public ResponseEntity<CustomerOutDtoV2> modifyUserPartialV2(@PathVariable long customerId, @RequestBody Map<String, Object> updates) throws CustomerNotFoundException {
        logger.info("Begin ModifyCustomerPartial V2");
        CustomerOutDtoV2 modifiedUser = customerService.modifyPartialV2(customerId, updates);
        return ResponseEntity.ok(modifiedUser);
    }

    @DeleteMapping("/v2/customers/{customerId}")
    public ResponseEntity<Void> deleteUserV2(@PathVariable long customerId) throws CustomerNotFoundException {
        logger.info("Deleting user V2 with id: {}", customerId);
        // El borrado puede usar el mismo método de la V1 si afecta a la misma tabla subyacente
        customerService.deleteV2(customerId);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<String> handleCustomerNotFound(CustomerNotFoundException e) {
        logger.error(e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> MethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(fieldName, message);
        });
        logger.error(exception.getMessage(), exception);
        return new ResponseEntity<>(ErrorResponse.validationError(errors), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        ErrorResponse error = ErrorResponse.generalError(500, "Internal Server Error");
        logger.error(exception.getMessage(), exception);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}