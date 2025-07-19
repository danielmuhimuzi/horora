package dribblesoft.application.hcStepsNavigationHandler;

import java.util.HashMap;
import java.util.Map;

public class StepExecutionBarrier {
    private final Map<Integer, Boolean> stepDone = new HashMap<>();

    public synchronized void markStepCompleted(int stepNumber) {
        stepDone.put(stepNumber, true);
    }

    public synchronized boolean isStepCompleted(int stepNumber) {
        return stepDone.getOrDefault(stepNumber, false);
    }

    public synchronized void waitUntilStepCompleted(int stepNumber) {
        while (!isStepCompleted(stepNumber)) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public synchronized void notifyAllSteps() {
        notifyAll();
    }
}
