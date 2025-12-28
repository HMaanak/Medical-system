import composite.ImagingElement;
import composite.ImagingExam;
import processors.Pipeline;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;


public class Platform {

    private final Queue<ImagingExam> exams = new LinkedList<>();
    private final List<ImagingExam> failedExams = new ArrayList<>();
    private final List<ImagingExam> processedExams = new ArrayList<>();

    public void addExam(ImagingExam exam) {
        if (exam != null) {
            exams.offer(exam);
        }
    }


    public void processExams(Pipeline pipeline) {
        while (!exams.isEmpty()) {
            ImagingExam exam = exams.poll();

            exam.process(pipeline);

            if (exam.hasFailed()) {
                failedExams.add(exam);
            } else {
                processedExams.add(exam);
            }
        }
    }

    public double findAverageScore() {
        double total = 0;
        int count = 0;

        for (ImagingExam exam : processedExams) {
            for (var element : exam.getElements()) {
                total += (((ImagingElement) element).getQualityScore());
                count++;
            }
        }

        return count == 0 ? 0 : total / count;
    }

    public List<ImagingExam> getFailedExams() {
        return failedExams;
    }

    public List<ImagingExam> getProcessedExams() {
        return processedExams;
    }


    public void printReports() {
        System.out.println("=== Processed Exams ===");
        for (ImagingExam exam : processedExams) {
            System.out.println("Exam ID: " + exam.getExamId());
            exam.getReport().forEach((k, result) -> {
                System.out.println("  " + k + " | Status: " + result.getStatus() + " | " + result.getMessage());
            });
            System.out.printf("  Average Quality Score: %.2f%n", exam.getElements().stream().mapToDouble(e -> ((ImagingElement) e).getQualityScore()).average().orElse(0));
        }

        System.out.println("\n=== Failed Exams ===");
        for (ImagingExam exam : failedExams) {
            System.out.println("Exam ID: " + exam.getExamId());
            exam.getReport().forEach((k, result) -> {
                System.out.println("  " + k + " | Status: " + result.getStatus() + " | " + result.getMessage());
            });
        }
    }
}
