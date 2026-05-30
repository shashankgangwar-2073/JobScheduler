package com.example;

import java.util.Random;

public class GenericTaskProcessor implements TaskProcessor{
    @Override
    public void processTask(Task task){
        Random random = new Random();
        if(random.nextBoolean()){
            System.out.println("Task id: "+task.taskId+" is processed successfully");
            return;
        }
        throw new RuntimeException("Failed to process task");
    }
}
