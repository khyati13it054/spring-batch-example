package com.example.springBatchDemo.config;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class FileCopyingTasklet implements Tasklet{

    Resource sourceDirectory;
    Resource targetDirectory;

    Logger logger = Logger.getLogger(FileCopyingTasklet.class.getName());

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        File sourceDir = sourceDirectory.getFile();
        Assert.state(sourceDir.isDirectory(), "The resource must be a directory");

        logger.log(Level.INFO,"Inside tasklet FileCopyingTasklet execute method");

        File[] files = sourceDir.listFiles();
        for (int i = 0; i < files.length; i++) {
            if("customers.csv".equals(files[i].getAbsoluteFile().getName() )){
                Path sourcePath = sourceDirectory.getFilePath().resolve(files[i].getAbsoluteFile().getName());
                Path destPath = targetDirectory.getFilePath().resolve(sourcePath.getFileName());
                logger.log(Level.INFO,"Inside tasklet execute method {0}",files[i].getAbsoluteFile().getName());
                if(destPath.getParent() == null) {
                    Files.createDirectories(destPath.getParent());
                }
                Files.copy(sourcePath,destPath, StandardCopyOption.REPLACE_EXISTING);
            }


        }
        return RepeatStatus.FINISHED;

    }

    public void setSourceDirectoryResource(Resource directory) {
        this.sourceDirectory = directory;
    }

    public void setTargetDirectoryResource(Resource directory) {
        this.targetDirectory = directory;
    }

}
