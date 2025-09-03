package com.example.employeemgmt.controller;

import com.example.employeemgmt.model.Employee;
import com.example.employeemgmt.service.EmployeeService;
import com.example.employeemgmt.service.EmployeeServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.JsonNode;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Optional;


public class EmployeeApiServlet extends HttpServlet {
    private final EmployeeService service = new EmployeeServiceImpl();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String path = req.getPathInfo(); 
        if (path == null || "/".equals(path)) {
            List<Employee> list = service.listActive();
            mapper.writeValue(resp.getWriter(), list); 
            return;
        }
        Integer id = parseIdOr400(path, resp);
        if (id == null) {
        	return;
        }

        Optional<Employee> found = service.get(id);
        if (found.isPresent()) {
        	mapper.writeValue(resp.getWriter(), found.get());
        }
        else {
        	resp.sendError(404, "Employee not found");
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        try {
            Employee incoming = mapper.readValue(req.getReader(), Employee.class);
            Employee created = service.create(incoming);
            resp.setStatus(201);
            mapper.writeValue(resp.getWriter(), created);
        } catch (IllegalArgumentException ex) {
            resp.sendError(400, ex.getMessage());
        } catch (RuntimeException ex) {
            resp.sendError(409, ex.getMessage());
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        Integer id = parseIdOr400(req.getPathInfo(), resp);
        if (id == null) {
        	return;
        }

        try {
            Employee incoming = mapper.readValue(req.getReader(), Employee.class);
            incoming.setId(id);
            boolean ok = service.update(incoming);
            if (ok) {
            	mapper.writeValue(resp.getWriter(), incoming);
            }
            else {
            	resp.sendError(404, "Employee not found");
            }
        } catch (IllegalArgumentException ex) {
            resp.sendError(400, ex.getMessage());
        }
    }
    
    
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            doPatch(req, resp);
        } else {
            super.service(req, resp);
        }
    }
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        Integer id = parseIdOr400(req.getPathInfo(), resp);
        if (id == null) {
            return;
        }

        Optional<Employee> existingOpt = service.get(id);
        if (existingOpt.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee not found");
            return;
        }

        Employee employee = existingOpt.get();

        JsonNode node = mapper.readTree(req.getReader());

        if (node.has("name")) {
            employee.setName(node.get("name").asText());
        }

        if (node.has("department")) {
            employee.setDepartment(node.get("department").asText());
        }

        if (node.has("email")) {
            employee.setEmail(node.get("email").asText());
        }

        if (node.has("salary")) {
            employee.setSalary(node.get("salary").decimalValue());
        }

        if (node.has("hireDate")) {
            employee.setHireDate(
                java.time.LocalDate.parse(node.get("hireDate").asText())
            );
        }

        if (node.has("active")) {
            employee.setActive(node.get("active").asBoolean());
        }

        try {
            boolean updated = service.update(employee);

            if (updated) {
                mapper.writeValue(resp.getWriter(), employee);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee not found");
            }
        } catch (IllegalArgumentException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = parseIdOr400(req.getPathInfo(), resp);
        if (id == null) return;

        boolean ok = service.delete(id);
        if (ok) resp.setStatus(204);
        else resp.sendError(404, "Employee not found");
    }


    private Integer parseIdOr400(String path, HttpServletResponse resp) throws IOException {
        try { return Integer.parseInt(path.substring(1)); }
        catch (Exception e) { resp.sendError(400, "Invalid id in path: " + path); return null; }
    }
}
