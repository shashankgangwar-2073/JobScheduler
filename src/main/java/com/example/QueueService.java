package com.example;

import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;

public class QueueService {
    private final PriorityBlockingQueue<Task> queue = new PriorityBlockingQueue<>(
            11,
            Comparator.comparingLong(task -> task.scheduledTime)
    );

    private static final QueueService INSTANCE;

    static {
        INSTANCE = new QueueService();
    }

    private QueueService(){}

    public static QueueService getInstance(){
        return INSTANCE;
    }

    public Task readTask(){
        try {

            return queue.take();

        } catch (Exception e){
            System.out.println(e);
        }
        return null;
    }

    public void addTask(Task task){
        queue.offer(task);
    }
}
