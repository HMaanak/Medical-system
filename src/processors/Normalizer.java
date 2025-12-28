package processors;

import composite.ImagingElement;
import composite.ImagingExam;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

import java.util.Map;
import java.util.Collections;

public class Normalizer implements ElementProcessor {

    @Override
    public boolean process(ImagingElement element, ImagingExam exam) {
        Map<String, Object> metadata = element.getMetaData();

        metadata.putIfAbsent("resolution", 1.0);
        metadata.putIfAbsent("modality", "UNKNOWN");

        exam.addResult(
                "Normalizer",
                element,
                new ProcessingResult(
                        "Normalizer",
                        Status.SUCCESS,
                        "Metadata normalized",
                        Collections.emptyMap()
                )
        );

        return true; 
    }
}
