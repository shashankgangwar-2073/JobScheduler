package com.example;

import java.time.Instant;

public class Main {
    public static void main(String[] args) {

        Thread cronThread = new Thread(new CronService());
        cronThread.start();

        WorkerManager workerManager = new WorkerManager(1);
        workerManager.startWorker();

        long currTime = Instant.now().getEpochSecond();
        Task task1 = new Task("task1", currTime, "", "", "user1");
        Task task2 = new Task("task2", currTime+10, "", "", "user2");
        Task task3 = new Task("task3", currTime+80, "", "", "user3");

        SchedulerService schedulerService = new SchedulerService();
        schedulerService.addTask(task1);
        schedulerService.addTask(task2);
        schedulerService.addTask(task3);

        try{
            Thread.sleep(120000);
        } catch (InterruptedException e){
            System.out.println(e);
        }

        TaskRepo taskRepo = TaskRepo.getInstance();

        System.out.println(taskRepo.getTaskRepoInstance());
    }
}
