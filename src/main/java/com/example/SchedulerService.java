package com.example;

import java.time.Instant;

public class SchedulerService {

    private final TaskRepo taskRepo;
    private final QueueService queueService;

    public SchedulerService(){
        taskRepo = TaskRepo.getInstance();
        queueService = QueueService.getInstance();
    }

    public void addTask(Task task){
        Long currTime = Instant.now().getEpochSecond();
        if(task.scheduledTime <= currTime + CONSTANTS.CRON_SCHEDULE_SECONDS){
            task.status = TaskStatus.QUEUED;
            queueService.addTask(task);
        }
        taskRepo.addTask(task);
    }
}
