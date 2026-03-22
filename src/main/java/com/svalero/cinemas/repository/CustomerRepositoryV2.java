package com.svalero.cinemas.repository;

import com.svalero.cinemas.domain.CustomerV2;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

// Cambiamos Customer por CustomerV2 en los genéricos
public interface CustomerRepositoryV2 extends CrudRepository<CustomerV2, Long> {

    List<CustomerV2> findAll();

    Optional<CustomerV2> findById(Long id);

    List<CustomerV2> findByName(String name);

    List<CustomerV2> findByMail(String mail);

    List<CustomerV2> findByAddress(String address);

    List<CustomerV2> findByNameAndAddressAndMail(String name, String address, String mail);

    List<CustomerV2> findByNameAndAddress(String name, String address);

    List<CustomerV2> findByNameAndMail(String name, String mail);

    List<CustomerV2> findByAddressAndMail(String address, String mail);


    @Query("select u FROM CustomerV2 u WHERE u.admitsAdvertising = :admitsAdvertising")
    List<CustomerV2> findAllUsersByAdmitsAdvertising(Boolean admitsAdvertising);
}

