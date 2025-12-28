package processors;

import composite.ImagingElement;
import composite.ImagingExam;
import reporting.ProcessingResult;
import reporting.ProcessingResult.Status;

import java.util.Collections;

public class NoiseReducer implements ElementProcessor {

    @Override
    public boolean process(ImagingElement element, ImagingExam exam) {
        byte[] data = element.getRawData();
        if (data != null) {
            //fake noise reduction algo
            for (int i = 0; i < data.length; i++) {
                data[i] = (byte)(data[i] * 0.95);
            }
        }

        exam.addResult(
                "NoiseReducer",
                element,
                new ProcessingResult(
                        "NoiseReducer",
                        Status.SUCCESS,
                        "Noise reduced",
                        Collections.emptyMap()
                )
        );

        return true;
    }
}
