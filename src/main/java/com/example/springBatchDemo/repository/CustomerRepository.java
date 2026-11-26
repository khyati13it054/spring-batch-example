package com.example.springBatchDemo.repository;

import com.example.springBatchDemo.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Integer> {

public static Logger logger =  Logger.getLogger("inside repo");

    default void log() {
        logger.log(Level.INFO,"inside repo");

    }


}
