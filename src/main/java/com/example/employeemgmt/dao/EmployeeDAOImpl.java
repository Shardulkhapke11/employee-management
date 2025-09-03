package com.example.employeemgmt.dao;



import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.employeemgmt.model.Employee;
import com.example.employeemgmt.util.Db;

public class EmployeeDAOImpl implements EmployeeDAO {

    @Override
    public List<Employee> findAllActive() {
        String sql = "SELECT id,name,department,email,salary,hire_date,active FROM employee WHERE active=1 ORDER BY id DESC";
        List<Employee> out = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("findAllActive failed", e);
        }
    }

    @Override
    public Optional<Employee> findById(int id) {
        String sql = "SELECT id,name,department,email,salary,hire_date,active FROM employee WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("findById failed", e);
        }
    }

    @Override
    public int save(Employee e) {
        String sql = "INSERT INTO employee (name,department,email,salary,hire_date,active) VALUES (?,?,?,?,?,?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getDepartment());
            ps.setString(3, e.getEmail());
            ps.setBigDecimal(4, e.getSalary());
            ps.setDate(5, Date.valueOf(e.getHireDate()));
            ps.setBoolean(6, e.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                throw new RuntimeException("No generated key returned");
            }
        } catch (SQLException ex) {
            throw new RuntimeException("save failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean update(Employee e) {
        String sql = "UPDATE employee SET name=?,department=?,email=?,salary=?,hire_date=?,active=? WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getDepartment());
            ps.setString(3, e.getEmail());
            ps.setBigDecimal(4, e.getSalary());
            ps.setDate(5, Date.valueOf(e.getHireDate()));
            ps.setBoolean(6, e.isActive());
            ps.setInt(7, e.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("update failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM employee WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("delete failed: " + ex.getMessage(), ex);
        }
    }

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setDepartment(rs.getString("department"));
        e.setEmail(rs.getString("email"));
        e.setSalary(rs.getBigDecimal("salary"));
        e.setHireDate(rs.getDate("hire_date").toLocalDate());
        e.setActive(rs.getBoolean("active"));
        return e;
    }
}
