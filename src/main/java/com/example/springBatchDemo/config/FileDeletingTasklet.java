package com.example.springBatchDemo.config;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.job.UnexpectedJobExecutionException;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class FileDeletingTasklet implements Tasklet{

    Resource directory;

    Logger logger = Logger.getLogger(FileDeletingTasklet.class.getName());

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        File dir = directory.getFile();
        Assert.state(dir.isDirectory(), "The resource must be a directory");
        logger.log(Level.INFO,"Inside tasklet execute method");

        File[] files = dir.listFiles();
        for (int i = 0; i < files.length; i++) {
            if("customers.csv".equals(files[i].getAbsoluteFile().getName() )){
                logger.log(Level.INFO,"Inside tasklet execute method",files[i].getAbsoluteFile().getName() );
                boolean deleted = files[i].delete();
                if (!deleted) {
                    throw new UnexpectedJobExecutionException("Could not delete file " +
                            files[i].getPath());
                }
            }


        }
        return RepeatStatus.FINISHED;

    }

    public void setDirectoryResource(Resource directory) {
        this.directory = directory;
    }

    public void afterPropertiesSet(){
        Assert.state(directory != null, "Directory must be set");
    }
}
