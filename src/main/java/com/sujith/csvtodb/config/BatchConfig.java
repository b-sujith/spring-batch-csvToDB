package com.sujith.csvtodb.config;

import javax.sql.DataSource;
import com.sujith.csvtodb.model.Employee;
import com.sujith.csvtodb.processor.EmployeeProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    @Bean
    public FlatFileItemReader<Employee> reader(){

        FlatFileItemReader<Employee> reader = new FlatFileItemReader<>();
        reader.setName("EmployeeCSVToDB");
        reader.setResource(new ClassPathResource("employees.csv"));
        reader.setLinesToSkip(1);

        DefaultLineMapper<Employee> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames(
                "id",
                "name",
                "department",
                "salary"
        );

        BeanWrapperFieldSetMapper<Employee> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Employee.class);

        lineMapper.setFieldSetMapper(fieldSetMapper);
        lineMapper.setLineTokenizer(tokenizer);

        reader.setLineMapper(lineMapper);

        return reader;
    }

    @Bean
    public EmployeeProcessor processor(){
        return new EmployeeProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<Employee> writer(DataSource datasource){

        return new JdbcBatchItemWriterBuilder<Employee>()
                .dataSource(datasource)
                .sql("""
                        INSERT INTO employee
                        (id, name, department, salary)
                        VALUES
                        (:id, :name, :department, :salary)
                        """)
                .beanMapped()
                .build();
    }

    @Bean
    public Step employeeStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<Employee> reader,
            EmployeeProcessor processor,
            JdbcBatchItemWriter<Employee> writer
            ){
        return new StepBuilder("employeeStep",jobRepository)
                .<Employee,Employee>chunk(2,transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Job employeeJob(JobRepository jobRepository,Step employeeStep){
        return new JobBuilder("employeeJob",jobRepository)
                .start(employeeStep)
                .incrementer(new RunIdIncrementer())
                .build();
    }
}
