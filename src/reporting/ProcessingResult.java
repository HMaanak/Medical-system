package reporting;

import java.util.Map;

public class ProcessingResult {
    public enum Status { SUCCESS, FAILED, SKIPPED };
    private final String stepName;
    private final Status status;                  
    private final String message;
    private final Map<String, Number> metrics;


    public ProcessingResult(String stepName, Status status, String message, Map<String, Number> metrics) {
        this.stepName = stepName;
        this.status = status;
        this.message = message;
        this.metrics = metrics;
    }


    public String getStepName() {
        return stepName;
    }


    public Status getStatus() {
        return status;
    }


    public String getMessage() {
        return message;
    }


    public Map<String, Number> getMetrics() {
        return metrics;
    }
    
    
}
