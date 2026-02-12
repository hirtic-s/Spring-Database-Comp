package com.hirticcrud.cruddemo.rest;

import com.hirticcrud.cruddemo.dao.EmployeeDAO;
import com.hirticcrud.cruddemo.entity.Employee;
import com.hirticcrud.cruddemo.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmployeeRestController {

    private JsonMapper jsonMapper;


    private EmployeeService employeeService;

    //inject employee DAO (use costumer injection)
    public EmployeeRestController(EmployeeService employeeService, JsonMapper jsonMapper){
        this.employeeService = employeeService;
        this.jsonMapper = jsonMapper;
    }

    //expose "/employees" and return a list of employees
    @GetMapping("/employees")
    public List<Employee> findAll() {
        return employeeService.findAll();
    }

    @GetMapping("/employees/{employeeID}")
    public Employee getEmployee(@PathVariable int employeeID){
        Employee theEmployee = employeeService.findById(employeeID);

        if(theEmployee==null){
            throw new RuntimeException("Employee ID not found - " + employeeID);
        }
        return theEmployee;
    }

    //add mapping for adding new employee - add new employee

    @PostMapping("/employees")
    public Employee addEmployee(@RequestBody Employee theEmployee) {

        theEmployee.setId(0);

        Employee dbEmployee = employeeService.save(theEmployee);
        return dbEmployee;
    }

    @PutMapping("/employees")
    public Employee updateEmployee(@RequestBody Employee theEmployee){
        Employee employee = employeeService.save(theEmployee);

        return employee;
    }

    @PatchMapping("/employees/{employeeID}")
    public Employee patchEmployee(@PathVariable int employeeID, @RequestBody Map<String,Object> patchPayload){
        Employee tempEmployee = employeeService.findById(employeeID);

        if(tempEmployee==null){
            throw new RuntimeException("Employee ID not found - "+employeeID);
        }

        if(patchPayload.containsKey(employeeID)){
            throw new RuntimeException("ID field is not allowed in the request body/JSON payload!");
        }

        Employee patchEmployee = jsonMapper.updateValue(tempEmployee,patchPayload);
        Employee dbEmployee = employeeService.save(patchEmployee);

        return dbEmployee;
    }

    @DeleteMapping("/employees/{employeeID}")
    public String deleteEmployee(@PathVariable int employeeID){

        Employee tempEmployee = employeeService.findById(employeeID);

        if(tempEmployee==null){
            throw new RuntimeException("Employee ID - "+employeeID+" does not exist!");
        }

        employeeService.deleteById(employeeID);

        return "Employee ID "+employeeID+" successfully!";
    }
}
