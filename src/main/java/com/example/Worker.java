package com.example;

import java.time.Instant;

public class Worker implements Runnable {
    private final QueueService queueService;
    private final TaskProcessor taskProcessor;

    public Worker(){
        queueService = QueueService.getInstance();
        taskProcessor = new GenericTaskProcessor();
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()){
            Task task = null;
            try{
                long currTime = Instant.now().getEpochSecond();
                task = queueService.readTask();
                if(task == null){
                    System.out.println("No task from queue, wait for 1 sec");
                    Thread.sleep(1000);
                    continue;
                }

                if(task.scheduledTime > currTime){
//                    System.out.println("Task received early, wait some time");
                    queueService.addTask(task);
                    Thread.sleep(1000);
                    continue;
                }

                if(task.status == TaskStatus.COMPLETED){
                    System.out.println("Task already processed");
                    continue;
                }
                taskProcessor.processTask(task);
                task.status = TaskStatus.COMPLETED;

            } catch (Exception e){

                if(task != null){
                    handleRetry(task);
                }
            }
        }
    }
    
    public void handleRetry(Task task){
        if(task.retryCount >= CONSTANTS.TASK_MAX_RETRY_COUNT){
            task.status = TaskStatus.FAILED;
            System.out.println("Task id: "+ task.taskId +"failed to process");
            return;
        }
        task.status = TaskStatus.QUEUED;
        task.retryCount++;
        task.scheduledTime = task.scheduledTime+15;
        System.out.println("Task id: "+ task.taskId +" retrying, count: "+ task.retryCount);
        queueService.addTask(task);

    }
}
