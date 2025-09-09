package com.example.Employee.controller;

import com.example.Employee.record.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("employees")
public class EmployeeController {

    private List<Employee> employees = new ArrayList<Employee>();
    private int id = 0;

    public void clear() {
        employees.clear();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@RequestBody Employee employee) {
        int id = ++this.id;
        Employee newEmployee = new Employee(id, employee.name(), employee.age(), employee.gender(), employee.salary());
        employees.add(newEmployee);
        return newEmployee;
    }


    @GetMapping("{id}")
    @ResponseStatus(HttpStatus.OK)
    public Employee getEmployeeById(@PathVariable int id) {
        for (Employee employee : employees) {
            if (employee.id().equals(id))
                return employee;
        }
        return null;
    }

    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public List<Employee> getMaleEmployees(@RequestParam(required = false) String gender) {
        if (gender == null) {
            return employees;
        }
        List<Employee> result = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.gender().compareToIgnoreCase(gender) == 0) {
                result.add(employee);
            }
        }
        return result;
    }

    @PutMapping()
    @ResponseStatus(HttpStatus.OK)
    public List<Employee> getMaleEmployees(@RequestBody Employee employee) {
        for (Employee e : employees) {
            if (e.id().equals(employee.id())) {
                employees.remove(e);
                employees.add(employee);
            }
        }
        return employees;
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployees(@PathVariable int id) {
        for (Employee employee : employees) {
            if (employee.id().equals(id)) {
                employees.remove(employee);
                break;
            }
        }
    }

    @GetMapping("/page")
    @ResponseStatus(HttpStatus.OK)
    public List<Employee> pageEmployees(@RequestParam int page, @RequestParam int size) {
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, employees.size());
        if (startIndex >= employees.size()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(employees.subList(startIndex, endIndex));
    }


}
