package com.example.springBatchDemo.config;

import com.example.springBatchDemo.entity.Customer;
import com.example.springBatchDemo.repository.CustomerRepository;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.boot.ApplicationRunner;

import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

import java.util.logging.Level;
import java.util.logging.Logger;


@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
public class SpringBatchConfig {

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    Logger logger = Logger.getLogger(String.valueOf(SpringBatchConfig.class));


    @Bean
    public FlatFileItemReader<Customer> reader(){
        FlatFileItemReader<Customer> itemReader = new FlatFileItemReader<>(new FileSystemResource("src/main/resources/customer/import/incoming/data/customers.csv"), lineMapper());
        itemReader.setName("Customer Reader");
        itemReader.setLinesToSkip(1);
        logger.log(Level.INFO,"inside read method- CustomerReader");
        return itemReader;
    }

    private DefaultLineMapper<Customer> lineMapper() {
        DefaultLineMapper<Customer> lineMapper = new DefaultLineMapper<>();
        logger.log(Level.INFO,"inside lineMapper");

        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("id", "firstName", "lastName", "email", "gender", "contactNo", "country", "dob");

        BeanWrapperFieldSetMapper<Customer> beanWrapperFieldSetMapper = new BeanWrapperFieldSetMapper<>();
        beanWrapperFieldSetMapper.setTargetType(Customer.class);

        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(beanWrapperFieldSetMapper);
        return lineMapper;
    }

    @Bean
    public ItemProcessor<Customer,Customer> itemProcessor(){
        logger.log(Level.INFO,"inside itemProcessor");
        return new CustomerItemProcessor();
    }

    @Bean
    public RepositoryItemWriter<Customer> repositoryItemWriter(){
        RepositoryItemWriter<Customer> repositoryItemWriter = new RepositoryItemWriter<>(customerRepository);
        logger.log(Level.INFO,"inside repositoryItemWriter");
        repositoryItemWriter.setMethodName("save");
        return repositoryItemWriter;
    }

    @Bean
    public Step csvDataLoad(){
        logger.log(Level.INFO,"inside csvDataLoad");

        return new StepBuilder("csv-upload-step", jobRepository)
                .<Customer, Customer>chunk(10)
                .reader(reader())
                .processor(itemProcessor())
                .writer(repositoryItemWriter())
                .taskExecutor(taskExecutor())
                .build();
    }

    @Bean
    public Step deleteFileFromIncoming() {
        logger.log(Level.INFO,"inside deleteFileFromIncoming");
        return new StepBuilder("delete-incoming-file",jobRepository)
                .tasklet(deleteTasklet())
                .build();
    }

    @Bean
    public Step copyFileToArchive(){
        logger.log(Level.INFO,"inside copyFileToArchive");
        return new StepBuilder("copy-to-archive", jobRepository)
                .tasklet(copyTaskLet())
                .build();
    }

    private Tasklet deleteTasklet() {
        FileDeletingTasklet tasklet = new FileDeletingTasklet();
        tasklet.setDirectoryResource(new FileSystemResource("src/main/resources/customer/import/incoming/data"));
        return tasklet;
    }

    private  Tasklet copyTaskLet()
    {
        FileCopyingTasklet tasklet = new FileCopyingTasklet();
        tasklet.setSourceDirectoryResource(new FileSystemResource("src/main/resources/customer/import/incoming/data/"));
        tasklet.setTargetDirectoryResource(new FileSystemResource("src/main/resources/customer/import/archive/"));
        return tasklet;
    }

    @Bean
    public SimpleAsyncTaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor asyncTaskExecutor = new SimpleAsyncTaskExecutor();
        asyncTaskExecutor.setConcurrencyLimit(2);
        return asyncTaskExecutor;
    }


    @Bean
    public Job runJob(){
        logger.log(Level.INFO,"inside runJob");
        
        return new JobBuilder("Customer-data-load", jobRepository)
                .flow(csvDataLoad())
                .next(copyFileToArchive())
                .next(deleteFileFromIncoming())
                .end()
                .build();

    }

    @Bean
    ApplicationRunner checkJobRepository(JobRepository jobRepository) {

        return args -> {
            logger.log(Level.INFO,"Repository proxy: "
                    + jobRepository.getClass().getName());

            logger.log(Level.INFO,"Target class: "
                    + org.springframework.aop.support.AopUtils
                    .getTargetClass(jobRepository).getName());
        };
    }


}
