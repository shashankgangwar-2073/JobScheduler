package com.example;

public class Task {
    String taskId;
    Long scheduledTime;
    String fileToExecute;
    String logFile;
    String userId;
    TaskStatus status;
    int retryCount;

    public Task(String taskId, Long scheduledTime, String fileToExecute, String logFile, String userId){
        this.taskId = taskId;
        this.scheduledTime=scheduledTime;
        this.fileToExecute=fileToExecute;
        this.logFile=logFile;
        this.userId=userId;
        status = TaskStatus.CREATED;
        retryCount=0;
    }
    @Override
    public String toString() {
        return "Task{" +
                "taskId='" + taskId + '\'' +
                ", scheduledTime=" + scheduledTime +
                ", userId='" + userId + '\'' +
                ", status=" + status +
                ", retryCount=" + retryCount +
                '}';
    }

    public synchronized boolean moveToQueue(){
        if(status != TaskStatus.CREATED){
            return false;
        }
        status = TaskStatus.QUEUED;
        return true;
    }
}
