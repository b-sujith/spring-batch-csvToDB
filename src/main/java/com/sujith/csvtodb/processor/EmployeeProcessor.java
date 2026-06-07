package com.sujith.csvtodb.processor;

import com.sujith.csvtodb.model.Employee;
import org.springframework.batch.item.ItemProcessor;

public class EmployeeProcessor  implements ItemProcessor<Employee,Employee> {

    @Override
    public Employee process(Employee item) throws Exception {
        item.setDepartment(item.getDepartment().toUpperCase());

        System.out.println("Processing: " + item);

        return item;
    }
}
