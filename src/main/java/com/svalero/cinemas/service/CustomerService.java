package com.svalero.cinemas.service;

import com.svalero.cinemas.domain.Customer;
import com.svalero.cinemas.domain.CustomerV2;
import com.svalero.cinemas.domain.dto.CustomerInDto;
import com.svalero.cinemas.domain.dto.CustomerOutDto;
import com.svalero.cinemas.domain.dto.CustomerOutDtoV2;
import com.svalero.cinemas.exception.CustomerNotFoundException;
import com.svalero.cinemas.repository.CustomerRepository;
import com.svalero.cinemas.repository.CustomerRepositoryV2; // Importamos el nuevo repo
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerRepositoryV2 customerRepositoryV2; // Inyectamos el repo de la V2

    @Autowired
    private ModelMapper modelMapper;


    //               VERSIÓN 1

    public List<CustomerOutDto> getAll(String name, String address, String mail) {
        List<Customer> customerList;
        boolean hasName = !name.isEmpty();
        boolean hasAddress = !address.isEmpty();
        boolean hasMail = !mail.isEmpty();

        if (hasName && hasAddress && hasMail) {
            customerList = customerRepository.findByNameAndAddressAndMail(name, address, mail);
        } else if (hasName && hasAddress) {
            customerList = customerRepository.findByNameAndAddress(name,address);
        } else if (hasName && hasMail) {
            customerList = customerRepository.findByNameAndMail(name,mail);
        } else if (hasAddress && hasMail) {
            customerList = customerRepository.findByAddressAndMail(address, mail);
        } else if (hasName) {
            customerList = customerRepository.findByName(name);
        } else if (hasAddress) {
            customerList = customerRepository.findByAddress(address);
        } else if (hasMail) {
            customerList = customerRepository.findByMail(mail);
        } else {
            customerList = customerRepository.findAll();
        }

        return modelMapper.map(customerList, new TypeToken<List<CustomerOutDto>>() {}.getType());
    }

    public Customer get(long id) throws CustomerNotFoundException {
        return customerRepository.findById(id).orElseThrow(CustomerNotFoundException::new);
    }

    public List<CustomerOutDto> getAllAd(boolean admitsAdvertising) {
        List<Customer> customers = customerRepository.findAllUsersByAdmitsAdvertising(admitsAdvertising);
        return modelMapper.map(customers, new TypeToken<List<CustomerOutDto>>() {}.getType());
    }

    public CustomerOutDto add(CustomerInDto customerInDto) {
        Customer customer = modelMapper.map(customerInDto, Customer.class);
        customer = customerRepository.save(customer);
        return modelMapper.map(customer, CustomerOutDto.class);
    }

    public CustomerOutDto modify(long customerId, CustomerInDto customerInDto) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId).orElseThrow(CustomerNotFoundException::new);
        modelMapper.map(customerInDto, customer);
        customerRepository.save(customer);
        return modelMapper.map(customer, CustomerOutDto.class);
    }

    public CustomerOutDto modifyPartial(Long customerId, Map<String, Object> updates) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(CustomerNotFoundException::new);
        modelMapper.map(updates, customer);
        customerRepository.save(customer);
        return modelMapper.map(customer, CustomerOutDto.class);
    }

    public void delete(long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId).orElseThrow(CustomerNotFoundException::new);
        customerRepository.delete(customer);
    }



    //               VERSIÓN 2

    public List<CustomerOutDtoV2> getAllV2(String name, String address, String mail) {
        List<CustomerV2> customerList;
        boolean hasName = !name.isEmpty();
        boolean hasAddress = !address.isEmpty();
        boolean hasMail = !mail.isEmpty();

        // Usamos el repository V2 para que nos traiga la entidad con el campo de la fecha
        if (hasName && hasAddress && hasMail) {
            customerList = customerRepositoryV2.findByNameAndAddressAndMail(name, address, mail);
        } else if (hasName && hasAddress) {
            customerList = customerRepositoryV2.findByNameAndAddress(name,address);
        } else if (hasName && hasMail) {
            customerList = customerRepositoryV2.findByNameAndMail(name,mail);
        } else if (hasAddress && hasMail) {
            customerList = customerRepositoryV2.findByAddressAndMail(address, mail);
        } else if (hasName) {
            customerList = customerRepositoryV2.findByName(name);
        } else if (hasAddress) {
            customerList = customerRepositoryV2.findByAddress(address);
        } else if (hasMail) {
            customerList = customerRepositoryV2.findByMail(mail);
        } else {
            customerList = customerRepositoryV2.findAll();
        }

        return modelMapper.map(customerList, new TypeToken<List<CustomerOutDtoV2>>() {}.getType());
    }

    public CustomerV2 getV2(long id) throws CustomerNotFoundException {
        return customerRepositoryV2.findById(id).orElseThrow(CustomerNotFoundException::new);
    }

    public List<CustomerOutDtoV2> getAllAdV2(boolean admitsAdvertising) {
        List<CustomerV2> customers = customerRepositoryV2.findAllUsersByAdmitsAdvertising(admitsAdvertising);
        return modelMapper.map(customers, new TypeToken<List<CustomerOutDtoV2>>() {}.getType());
    }

    public CustomerOutDtoV2 addV2(CustomerInDto customerInDto) {
        CustomerV2 customer = modelMapper.map(customerInDto, CustomerV2.class);

        // Genero la fecha de registro actual automáticamente desde el backend antes de guardar.
        customer.setRegistrationDate(LocalDate.now());

        customer = customerRepositoryV2.save(customer);
        return modelMapper.map(customer, CustomerOutDtoV2.class);
    }

    public CustomerOutDtoV2 modifyV2(long customerId, CustomerInDto customerInDto) throws CustomerNotFoundException {
        CustomerV2 customer = customerRepositoryV2.findById(customerId).orElseThrow(CustomerNotFoundException::new);

        // PROTEGO LA FECHA: Como el InDto no tiene registrationDate, el ModelMapper podría ponerla a null.
        // Me guardo la fecha original en una variable...
        LocalDate originalRegistrationDate = customer.getRegistrationDate();

        // mapeo los nuevos datos encima del cliente
        modelMapper.map(customerInDto, customer);

        // le vuelvo a poner su fecha original.
        customer.setRegistrationDate(originalRegistrationDate);

        customerRepositoryV2.save(customer);
        return modelMapper.map(customer, CustomerOutDtoV2.class);
    }

    public CustomerOutDtoV2 modifyPartialV2(Long customerId, Map<String, Object> updates) throws CustomerNotFoundException {
        CustomerV2 customer = customerRepositoryV2.findById(customerId).orElseThrow(CustomerNotFoundException::new);

        // En los PATCH, ModelMapper solo actualiza lo que venga en el Map, así que la fecha está a salvo.
        modelMapper.map(updates, customer);

        customerRepositoryV2.save(customer);
        return modelMapper.map(customer, CustomerOutDtoV2.class);
    }

    // El delete realmente borra de la misma base de datos.
    // Podría usar el método de la V1, pero creo este por consistencia de código.
    public void deleteV2(long customerId) throws CustomerNotFoundException {
        CustomerV2 customer = customerRepositoryV2.findById(customerId).orElseThrow(CustomerNotFoundException::new);
        customerRepositoryV2.delete(customer);
    }
}