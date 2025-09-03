package com.example.employeemgmt.dao;

import java.util.List;
//import java.util.List;
import java.util.Optional;

import com.example.employeemgmt.model.Employee;

public interface EmployeeDAO {
    List<Employee> findAllActive();
    Optional<Employee> findById(int id);
    int save(Employee e);           
    boolean update(Employee e);    
    boolean deleteById(int id);     
}
