package com.example.springBatchDemo.controller;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.logging.Logger;

@RestController
@RequestMapping("/job")
public class JobController {

    @Autowired
    JobOperator jobLauncher;

    @Autowired
    Job job;

    @RequestMapping(value = "/importCSV", method = RequestMethod.POST)
    public void importCsvToDB() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {

        Logger.getLogger("inside controller");
        JobParameters jobParameter= new JobParametersBuilder().addLong("startAt",System.currentTimeMillis()).toJobParameters();
        jobLauncher.start(job,jobParameter);

    }
}
