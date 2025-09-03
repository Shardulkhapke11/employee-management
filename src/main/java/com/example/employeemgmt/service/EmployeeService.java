package com.example.employeemgmt.service;


import java.util.List;
import java.util.Optional;

import com.example.employeemgmt.model.Employee;

public interface EmployeeService {
    List<Employee> listActive();
    Optional<Employee> get(int id);
    Employee create(Employee e);
    boolean update(Employee e);
    boolean delete(int id);
}
