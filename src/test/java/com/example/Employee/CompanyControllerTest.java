package com.example.Employee;

import com.example.Employee.controller.CompanyController;
import com.example.Employee.record.Company;

import com.example.Employee.record.Employee;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CompanyControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CompanyController controller;

    @BeforeEach
    public void setup() {
        controller.clear();
    }

    @Test
    public void should_return_created_company_when_post() throws Exception {
        String requestBody = """
                {
                "name": "spring"
                }
                """;
        MockHttpServletRequestBuilder request = post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("spring"));
    }


    @Test
    public void should_return_company_when_update_name() throws Exception {
        String requestBody = """
                {
                "name": "newSpring"
                }
                """;
        Company company = new Company(null, "spring");
        Company except = controller.create(company);
        MockHttpServletRequestBuilder request = put("/companies/" + except.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("newSpring"));
    }

    @Test
    public void should_success_when_delete_company() throws Exception {
        Company company = new Company(null, "spring");
        Company expect = controller.create(company);
        MockHttpServletRequestBuilder request = delete("/companies/" + expect.getId())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNoContent());
    }

    @Test
    public void should_return_company_when_get_company_by_id() throws Exception {
        setup();
        Company company = new Company(null, "spring");
        Company expect = controller.create(company);
        MockHttpServletRequestBuilder request = get("/companies/" + expect.getId())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expect.getId()))
                .andExpect(jsonPath("$.name").value(expect.getName()));

    }

    @Test
    public void should_return_companies_when_get_list() throws Exception {
        setup();
        Company company1 = new Company(null, "spring1");
        Company company2 = new Company(null, "spring2");
        controller.create(company1);
        controller.create(company2);
        MockHttpServletRequestBuilder request = get("/companies")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void should_return_companies_when_get_list_by_page() throws Exception {
        setup();
        List<Company> companies = new ArrayList<Company>();
        setup();
        companies.add(new Company(null, "spring1"));
        companies.add(new Company(null, "spring2"));
        companies.add(new Company(null, "spring3"));
        companies.add(new Company(null, "spring4"));
        companies.add(new Company(null, "spring5"));
        companies.add(new Company(null, "spring6"));
        for (Company company : companies) {
            controller.create(company);
        }
        MockHttpServletRequestBuilder request = get("/companies?page=1&size=5")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }


}
