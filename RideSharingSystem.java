import java.io.IOException;
import java.util.concurrent.*;
import java.util.logging.*;

class Ride {
    private final int rideID;
    public Ride(int rideID) { this.rideID = rideID; }
    public int getRideID() { return rideID; }
}

class TaskQueue {
    private final BlockingQueue<Ride> queue = new LinkedBlockingQueue<>();
    public void addTask(Ride ride) { queue.add(ride); }
    public Ride getTask() throws InterruptedException { return queue.poll(2, TimeUnit.SECONDS); }
    public boolean isEmpty() { return queue.isEmpty(); }
}

class RideProcessor implements Runnable {
    private final TaskQueue taskQueue;
    @SuppressWarnings("NonConstantLogger")
    private final Logger logger;
    public RideProcessor(TaskQueue taskQueue, Logger logger) {
        this.taskQueue = taskQueue;
        this.logger = logger;
    }

    @Override
    @SuppressWarnings("LoggerStringConcat")
    public void run() {
        while (!taskQueue.isEmpty()) {
            try {
                Ride ride = taskQueue.getTask();
                if (ride != null) {
                    logger.info(Thread.currentThread().getName() + " processing Ride ID: " + ride.getRideID());
                    // Thread.sleep(500); // Simulate delay
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.severe("Thread interrupted: " + e.getMessage());
            } catch (Exception e) {
                logger.severe("Error processing ride: " + e.getMessage());
            }
        }
        logger.info(Thread.currentThread().getName() + " finished processing.");
    }
}

public class RideSharingSystem {
    private static final Logger logger = Logger.getLogger(RideSharingSystem.class.getName());

    static {
        try {
            // FileHandler writes logs to a file named rides.log
            FileHandler fileHandler = new FileHandler("rides.log", true); // true for append mode
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.INFO);

            logger.setUseParentHandlers(false); // Turn off default console handler
            logger.addHandler(consoleHandler);
            logger.addHandler(fileHandler);

            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            System.err.println("Failed to initialize logger FileHandler: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        TaskQueue queue = new TaskQueue();

        for (int i = 1; i <= 10; i++) {
            queue.addTask(new Ride(i));
        }

        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            executor.execute(new RideProcessor(queue, logger));
        }

        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            logger.warning("Executor interrupted.");
        }

        logger.info("All rides are processed.");
    }
}
