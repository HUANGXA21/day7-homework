package com.example.Employee;

import com.example.Employee.controller.EmployeeController;
import com.example.Employee.record.Employee;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EmployeeControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EmployeeController employeeController;

    @BeforeEach
    public void setup() {
        employeeController.clear();
    }

    @Test
    public void should_return_created_employee_when_post() throws Exception {
        String requestBody = """
                {
                "name": "John Smith",
                "age": 32,
                "gender": "Male",
                "salary": 5000.0
                }
                """;
        MockHttpServletRequestBuilder request = post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.age").value(32))
                .andExpect(jsonPath("$.gender").value("Male"))
                .andExpect(jsonPath("$.salary").value(5000.0));
    }

    @Test
    public void should_return_employee_when_get_employee_with_id_exist() throws Exception {
        Employee employee = new Employee(null, "John Smith", 32, "Male", 5000.0);
        Employee expect = employeeController.create(employee);
        MockHttpServletRequestBuilder request = get("/employees/" + expect.id())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expect.id()))
                .andExpect(jsonPath("$.name").value(expect.name()))
                .andExpect(jsonPath("$.age").value(expect.age()))
                .andExpect(jsonPath("$.gender").value(expect.gender()))
                .andExpect(jsonPath("$.salary").value(expect.salary()));
    }

    @Test
    public void should_return_males__when_get_employees_by_male() throws Exception {
        setup();
        Employee employee1 = new Employee(null, "John Smith", 32, "Male", 5000.0);
        Employee employee2 = new Employee(null, "Lily", 38, "Female", 5000.0);
        Employee expect = employeeController.create(employee1);
        employeeController.create(employee2);
        MockHttpServletRequestBuilder request = get("/employees?gender=Male")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(expect.id()))
                .andExpect(jsonPath("$[0].name").value(expect.name()))
                .andExpect(jsonPath("$[0].age").value(expect.age()))
                .andExpect(jsonPath("$[0].gender").value(expect.gender()))
                .andExpect(jsonPath("$[0].salary").value(expect.salary()));
    }

    @Test
    public void should_return_employees__when_get_list() throws Exception {
        setup();
        Employee employee1 = new Employee(null, "John Smith", 32, "Male", 5000.0);
        Employee employee2 = new Employee(null, "Lily", 38, "Female", 5000.0);
        employeeController.create(employee1);
        employeeController.create(employee2);
        MockHttpServletRequestBuilder request = get("/employees")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void should_return_employee__when_update_age_and_salary() throws Exception {
        setup();
        String requestBody = """
                {
                "id" : 1,
                "name": "John Smith",
                "age": 18,
                "gender": "Male",
                "salary": 4000.0
                }
                """;
        Employee employee = new Employee(null, "John Smith", 32, "Male", 5000.0);
        Employee employee1 = employeeController.create(employee);
        MockHttpServletRequestBuilder request = put("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @Test
    public void should_success_when_delete_employee() throws Exception {

        Employee employee = new Employee(null, "John Smith", 32, "Male", 5000.0);
        Employee expect = employeeController.create(employee);
        MockHttpServletRequestBuilder request = delete("/employees/" + expect.id())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNoContent());

    }

    @Test
    public void should_return_page_query_when__employee() throws Exception {

        List<Employee> employeeList = new ArrayList<>();

        employeeList.add(new Employee(null, "John1", 32, "Male", 5000.0));
        employeeList.add(new Employee(null, "John2", 32, "Male", 5000.0));
        employeeList.add(new Employee(null, "John3", 32, "Male", 5000.0));
        employeeList.add(new Employee(null, "John4", 32, "Male", 5000.0));
        employeeList.add(new Employee(null, "John5", 32, "Male", 5000.0));
        employeeList.add(new Employee(null, "John6", 32, "Male", 5000.0));
        for (Employee e : employeeList) {
            employeeController.create(e);
        }
        MockHttpServletRequestBuilder request = get("/employees/page?page=1&size=5")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
        setup();

    }

}
