package com.example.crud.controller;
import com.example.crud.model.Employee;
import com.example.crud.repository.EmployeeRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private static final Logger logger = LogManager.getLogger(EmployeeController.class);
    private final EmployeeRepository repository;

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Get all employees
    @GetMapping
    public ResponseEntity<List<Employee>> getAll() {
        logger.info("Fetching all employees");
        return ResponseEntity.ok(repository.findAll());
    }

    // Create employee
    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody Employee employee) {
        logger.info("Inserting employee: {}", employee.getFirstName());
        Employee saved = repository.save(employee);
        return ResponseEntity.ok(saved);
    }

    // Update employee
    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(@PathVariable int id, @RequestBody Employee employee) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setFirstName(employee.getFirstName());
                    existing.setLastName(employee.getLastName());
                    existing.setSalary(employee.getSalary());
                    logger.info("Updating employee id: {}", id);
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElseGet(() -> {
                    logger.warn("Employee with id {} not found for update", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // Delete employee
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            logger.info("Deleted employee id: {}", id);
            return ResponseEntity.ok("Deleted employee with id: " + id);
        } else {
            logger.warn("Employee with id {} not found for deletion", id);
            return ResponseEntity.notFound().build();
        }
    }
}
