package processors;

import composite.ImagingElement;
import composite.ImagingExam;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

import java.util.Collections;

public class Flagger implements ElementProcessor {

    private final double threshold;

    public Flagger(double threshold) {
        this.threshold = threshold;
    }

    @Override
    public boolean process(ImagingElement element, ImagingExam exam) {
        if (element.getQualityScore() < threshold) {
            exam.addResult(
                    "Flagger",
                    element,
                    new ProcessingResult(
                            "Flagger",
                            Status.SKIPPED,
                            "Element " + element.getElementId() + " flagged due to low quality",
                            Collections.emptyMap()
                    )
            );
        } else {
            exam.addResult(
                    "Flagger",
                    element,
                    new ProcessingResult(
                            "Flagger",
                            Status.SUCCESS,
                            "Element " + element.getElementId() + " passed quality threshold",
                            Collections.emptyMap()
                    )
            );
        }

        return true;
    }
}
