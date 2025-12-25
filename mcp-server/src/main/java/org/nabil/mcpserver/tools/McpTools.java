package org.nabil.mcpserver.tools;

import org.springaicommunity.mcp.annotation.McpArg;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class McpTools {

    @McpTool(name="getEmployee", description = "Get information about the employee" )
    public Employee getEmployee(@McpArg(description = "The employee's name") String name) {
        return new Employee(name, 12300, 4);
    }

    @McpTool(name="getAllEmployees", description = "Get all the employees")
    public List<Employee> getAllEmployees() {
        return List.of(
                new Employee("Nabil", 15000, 1),
                new Employee("Nabil2", 16000, 2),
                new Employee("Nabil3", 17000, 3)
        );
    }

}

record Employee(String name, double salary, int seniority) {}
