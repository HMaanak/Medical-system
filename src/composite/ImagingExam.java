package composite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import processors.Pipeline;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

public class ImagingExam {
    private String examId,patientId,examType;
    private long timeStamp;
    private List<Element> elements;
    private Map<String,ProcessingResult> report;
    
    public ImagingExam(String examId, String patientId, String examType, long timeStamp, List<Element> elements,
            Map<String, ProcessingResult> report) {
        this.examId = examId;
        this.patientId = patientId;
        this.examType = examType;
        this.timeStamp = timeStamp;
        this.elements = elements != null ? elements : new ArrayList<>();
        this.report = new HashMap<>();
    }

    public void process(Pipeline pipeline){
        Objects.requireNonNull(pipeline,"Pipeline must not be null");
        pipeline.execute(this);
    }

    public boolean hasFailed() {
        return report.values().stream().anyMatch(result -> result.getStatus() == Status.FAILED);
    }

    public void addResult(String processorName, ImagingElement element, ProcessingResult result) {
        if (processorName == null || element == null || result == null) {
            throw new IllegalArgumentException("Processor, element, and result must be non-null");
        }
    
        String key = processorName + ":" + element.getElementId();
        report.put(key, result);
    }


    public String getExamId() {
        return examId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getExamType() {
        return examType;
    }

    public long getTimeStamp() {
        return timeStamp;
    }

    public List<Element> getElements() {
        return elements;
    }

    public Map<String, ProcessingResult> getReport() {
        return report;
    }


}
