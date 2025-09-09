package com.example.Employee.controller;

import com.example.Employee.record.Company;
import com.example.Employee.record.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("companies")
public class CompanyController {
    private List<Company> companies = new ArrayList<Company>();
    private int id = 0;

    public void clear() {
        companies.clear();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Company create(@RequestBody Company company) {
        int id = ++this.id;
        company.setId(id);
        companies.add(company);
        return company;
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Company update(@PathVariable int id, @RequestBody Company updatedCompany) {
        Company company = companies.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Company not found with id: " + id));

        company.setName(updatedCompany.getName());
        return company;
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany(@PathVariable int id) {
        for (Company company : companies) {
            if (company.getId().equals(id)) {
                companies.remove(company);
                break;
            }
        }
    }

    @GetMapping("{id}")
    @ResponseStatus(HttpStatus.OK)
    public Company getCompanyById(@PathVariable int id) {
        for (Company company : companies) {
            if (company.getId().equals(id))
                return company;
        }
        return null;
    }

    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public List<Company> getCompanies(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        if(page==null&&size==null){
            return companies;
        }
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, companies.size());
        if (startIndex >= companies.size()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(companies.subList(startIndex, endIndex));
    }
}
