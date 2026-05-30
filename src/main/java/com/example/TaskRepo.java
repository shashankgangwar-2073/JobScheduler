package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TaskRepo {
    private final static TaskRepo TASK_REPO_INSTANCE;
    private final List<Task> tasks = new CopyOnWriteArrayList<>();
    static {
        TASK_REPO_INSTANCE = new TaskRepo();
    }

    private TaskRepo(){}

    public static TaskRepo getInstance(){
        return TASK_REPO_INSTANCE;
    }

    public List<Task> getTaskRepoInstance(){
        return tasks;
    }

    public List<Task> getTaskInTimeWindow(Long startTime, Long endTime, TaskStatus status) {
        List<Task> requiredTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (task.scheduledTime >= startTime && task.scheduledTime < endTime && task.status.equals(status)) {
                requiredTasks.add(task);
            }
        }
        return requiredTasks;
    }

    public void addTask(Task task){
        tasks.add(task);
    }

}
