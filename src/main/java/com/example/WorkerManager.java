package com.example;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WorkerManager {
    private int NUMBER_OF_WORKERS = 1;
    ExecutorService executorService;
    public WorkerManager(int n){
        NUMBER_OF_WORKERS = n;
        executorService = Executors.newFixedThreadPool(n);
    }
     public void startWorker(){
        for(int i=0;i<NUMBER_OF_WORKERS;i++){
            Worker worker = new Worker();
            executorService.submit(worker);
        }
     }
}
