package com.example.crud;

import com.example.crud.model.Employee;
import com.example.crud.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class CrudApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrudApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(EmployeeRepository repository) {
        return args -> {
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println("\n--- Employee CLI ---");
                System.out.println("1. Add Employee");
                System.out.println("2. List Employees");
                System.out.println("3. Find Employee by ID");
                System.out.println("4. Update Employee");
                System.out.println("5. Delete Employee");
                System.out.println("6. Exit");
                System.out.print("Choose an option: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter first name: ");
                        String firstName = scanner.nextLine();
                        System.out.print("Enter last name: ");
                        String lastName = scanner.nextLine();
                        System.out.print("Enter salary: ");
                        int salary = scanner.nextInt();

                        Employee emp = new Employee();
                        emp.setFirstName(firstName);
                        emp.setLastName(lastName);
                        emp.setSalary(salary);

                        repository.save(emp);
                        System.out.println(" Employee added!");
                    }
                    case 2 -> {
                        List<Employee> employees = repository.findAll();
                        if (employees.isEmpty()) {
                            System.out.println(" No employees found.");
                        } else {
                            employees.forEach(e ->
                                    System.out.println("ID: " + e.getId() +
                                            ", Name: " + e.getFirstName() + " " + e.getLastName() +
                                            ", Salary: " + e.getSalary()));
                        }
                    }
                    case 3 -> {
                        System.out.print("Enter ID: ");
                        int id = scanner.nextInt();
                        repository.findById(id)
                                .ifPresentOrElse(
                                        e -> System.out.println("ID: " + e.getId() +
                                                ", Name: " + e.getFirstName() + " " + e.getLastName() +
                                                ", Salary: " + e.getSalary()),
                                        () -> System.out.println(" Employee not found")
                                );
                    }
                    case 4 -> {
                        System.out.print("Enter ID of employee to update: ");
                        int updId = scanner.nextInt();
                        scanner.nextLine(); // consume newline
                        Optional<Employee> optEmp = repository.findById(updId);

                        if (optEmp.isPresent()) {
                            Employee emp = optEmp.get();
                            System.out.println("Current: " +
                                    emp.getFirstName() + " " + emp.getLastName() +
                                    " (Salary: " + emp.getSalary() + ")");

                            System.out.print("Enter new first name (or press Enter to keep '" + emp.getFirstName() + "'): ");
                            String newFirst = scanner.nextLine();
                            if (!newFirst.trim().isEmpty()) emp.setFirstName(newFirst);

                            System.out.print("Enter new last name (or press Enter to keep '" + emp.getLastName() + "'): ");
                            String newLast = scanner.nextLine();
                            if (!newLast.trim().isEmpty()) emp.setLastName(newLast);

                            System.out.print("Enter new salary (or -1 to keep " + emp.getSalary() + "): ");
                            int newSalary = scanner.nextInt();
                            if (newSalary >= 0) emp.setSalary(newSalary);

                            repository.save(emp);
                            System.out.println(" Employee updated!");
                        } else {
                            System.out.println(" Employee not found.");
                        }
                    }
                    case 5 -> {
                        System.out.print("Enter ID: ");
                        int delId = scanner.nextInt();
                        repository.deleteById(delId);
                        System.out.println(" Employee deleted (if existed).");
                    }
                    case 6 -> {
                        System.out.println(" Exiting...");
                       System.exit(0);
                    }
                    default -> System.out.println(" Invalid choice, try again.");
                }
            }
        };
    }
}