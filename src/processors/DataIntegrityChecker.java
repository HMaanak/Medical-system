package processors;

import composite.ImagingElement;
import composite.ImagingExam;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

import java.util.Collections;

public class DataIntegrityChecker implements ElementProcessor {

    @Override
    public boolean process(ImagingElement element, ImagingExam exam) {
        if (element.getRawData() == null || element.getRawData().length == 0) {
            exam.addResult(
                    "DataIntegrityChecker",
                    element,
                    new ProcessingResult(
                            "DataIntegrityChecker",
                            Status.FAILED,
                            "Missing or empty raw data for element " + element.getElementId(),
                            Collections.emptyMap()
                    )
            );
            return false; 
        }

        exam.addResult(
                "DataIntegrityChecker",
                element,
                new ProcessingResult(
                        "DataIntegrityChecker",
                        Status.SUCCESS,
                        "Raw data present",
                        Collections.emptyMap()
                )
        );
        return true;
    }
}
