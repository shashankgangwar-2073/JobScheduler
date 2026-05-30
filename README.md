# Job Scheduler

A simple, in-memory asynchronous job scheduler built in Java. It allows scheduling tasks for future execution, processing them asynchronously using worker threads, and handling task retries in case of failures.

## Features
- **Task Scheduling**: Schedule tasks to run at a specific Unix timestamp.
- **Immediate & Future Execution**: Tasks scheduled within the next 60 seconds are queued directly, while future tasks are periodically pulled by a cron service.
- **Task Retries**: Tasks that fail during execution are retried up to 3 times, with a 15-second delay between retries.
- **Concurrent Processing**: Manages a pool of worker threads that pull tasks from a priority queue based on their scheduled execution time.

## Block Diagram

```mermaid
graph TD
    Client[Client / Main] -->|1. Adds Task| SS[SchedulerService]
    SS -->|2a. If within 60s| QS[QueueService PriorityQueue]
    SS -->|2b. Always adds| TR[TaskRepo In-Memory List]
    
    CS[CronService Background Thread] -->|3a. Polls every 60s| TR
    CS -->|3b. Moves upcoming tasks| QS
    
    WM[WorkerManager] -->|Starts| W[Worker Threads]
    W -->|4. Reads Task| QS
    W -->|5a. If time not reached| QS
    W -->|5b. Executes| TP[TaskProcessor]
    TP -->|6a. Success| StatusC[Mark COMPLETED]
    TP -->|6b. Failure| Retry[Handle Retry]
    Retry -->|7. Re-queue +15s| QS
```

## Sequence Diagram

```mermaid
sequenceDiagram
    participant Main as Client / Main
    participant SchedulerService
    participant TaskRepo
    participant QueueService
    participant CronService
    participant Worker
    participant TaskProcessor

    Main->>SchedulerService: addTask(task)
    alt is task scheduled within next 60s?
        SchedulerService->>QueueService: addTask(task)
    end
    SchedulerService->>TaskRepo: addTask(task)

    loop Every 60 seconds
        CronService->>TaskRepo: getTasksInTimeWindow(currTime, currTime + 60s)
        TaskRepo-->>CronService: list of tasks
        loop For each task
            CronService->>QueueService: addTask(task)
        end
    end

    loop Continually polling
        Worker->>QueueService: readTask()
        QueueService-->>Worker: task
        alt is scheduledTime > currTime?
            Worker->>QueueService: addTask(task) (Re-queue and wait)
        else time has reached
            Worker->>TaskProcessor: processTask(task)
            alt Success
                TaskProcessor-->>Worker: return successfully
                Worker->>Worker: task.status = COMPLETED
            else Failure
                TaskProcessor-->>Worker: throw RuntimeException
                Worker->>Worker: handleRetry(task)
                Worker->>QueueService: addTask(task) (Re-queue with +15s delay)
            end
        end
    end
```

## Core Components
* **`Task`**: Represents a unit of work containing an ID, scheduled timestamp, user ID, status (`CREATED`, `QUEUED`, `COMPLETED`, `FAILED`), and retry count.
* **`TaskRepo`**: A singleton in-memory repository (backed by `CopyOnWriteArrayList`) storing all created tasks.
* **`QueueService`**: A singleton wrapper around a `PriorityBlockingQueue` that orders tasks by their `scheduledTime`.
* **`SchedulerService`**: The entry point for the client to submit new tasks.
* **`CronService`**: A background thread running every 60 seconds to sweep and move upcoming tasks from `TaskRepo` to the `QueueService`.
* **`WorkerManager` & `Worker`**: The consumer side. Workers constantly poll the `QueueService` and execute tasks via a `TaskProcessor`.
* **`TaskProcessor`**: An interface for executing tasks. The default `GenericTaskProcessor` simulates execution with a 50% chance of random failure to demonstrate the retry mechanism.

## Getting Started
You can compile and run this project using Maven or any standard Java IDE. Ensure you have Java 8 or higher installed.

```bash
# Compile and package
mvn clean package

# Run the main application
java -cp target/classes com.example.Main
```
