package com.example;

import java.time.Instant;
import java.util.List;

public class CronService implements Runnable {
    private final QueueService queueService;
    private final TaskRepo taskRepo;

    public CronService(){
        queueService = QueueService.getInstance();
        taskRepo = TaskRepo.getInstance();
    }

    @Override
    public void run(){

        while(!Thread.currentThread().isInterrupted()){
            Long currTime = Instant.now().getEpochSecond();
            Long endTime = Instant.now().plusSeconds(60).getEpochSecond();
            List<Task> tasks = taskRepo.getTaskInTimeWindow(currTime, endTime, TaskStatus.CREATED);

            for(Task task: tasks){
                if(task.moveToQueue()){
                    queueService.addTask(task);
                    System.out.println("Added task through cron");
                } else {
                    System.out.println("Added already added to queue");
                }
            }
            try{
                Thread.sleep(60*1000);
            } catch (InterruptedException e){
                System.out.println(e);
                Thread.currentThread().interrupt();
            }
        }
    }
}
