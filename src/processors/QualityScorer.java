package processors;

import composite.ImagingElement;
import composite.ImagingExam;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

import java.util.Collections;

public class QualityScorer implements ElementProcessor {

    @Override
    public boolean process(ImagingElement element, ImagingExam exam) {
        double score = 100.0;


        if (element.getRawData() == null || element.getRawData().length < 10) {
            score -= 50;
        }

        Object resObj = element.getMetaData().get("resolution");
        if (resObj instanceof Double res && res < 1.0) {
            score -= 20;
        }

        element.setQualityScore(Math.max(0, Math.min(score, 100)));

        exam.addResult(
                "QualityScorer",
                element,
                new ProcessingResult(
                        "QualityScorer",
                        Status.SUCCESS,
                        "Quality score computed: " + element.getQualityScore(),
                        Collections.emptyMap()
                )
        );

        return true;
    }
}
