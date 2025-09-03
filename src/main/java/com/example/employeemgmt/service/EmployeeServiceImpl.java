package com.example.employeemgmt.service;



import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.example.employeemgmt.dao.EmployeeDAO;
import com.example.employeemgmt.dao.EmployeeDAOImpl;
import com.example.employeemgmt.model.Employee;

public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeDAO dao = new EmployeeDAOImpl();

    @Override public List<Employee> listActive() { return dao.findAllActive(); }
    @Override public Optional<Employee> get(int id) { return dao.findById(id); }

    @Override
    public Employee create(Employee e) {
        validate(e, true);
        int id = dao.save(e);
        e.setId(id);
        return e;
    }

    @Override
    public boolean update(Employee e) {
        validate(e, false);
        return dao.update(e);
    }

    @Override
    public boolean delete(int id) { return dao.deleteById(id); }

    private void validate(Employee e, boolean creating) {
        if (e.getName() == null || e.getName().isBlank())
            throw new IllegalArgumentException("Name is required");
        if (e.getDepartment() == null || e.getDepartment().isBlank())
            throw new IllegalArgumentException("Department is required");
        if (e.getEmail() == null || !e.getEmail().contains("@"))
            throw new IllegalArgumentException("Valid email is required");
        if (e.getSalary() == null || e.getSalary().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Salary must be >= 0");
        if (e.getHireDate() == null)
            throw new IllegalArgumentException("Hire date is required");
        if (!creating && e.getId() <= 0)
            throw new IllegalArgumentException("Valid id required for update");
    }
}
