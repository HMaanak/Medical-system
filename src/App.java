import composite.*;
import processors.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class App {

    public static void main(String[] args) {

        ImagingElement element1 = new ImagingElement(
                "E001",
                new byte[]{1,2,3,4,5,6,7,8,9,10}, 
                null, 
                Collections.emptyList() 
        );

        ImagingElement element2 = new ImagingElement(
                "E002",
                new byte[]{}, 
                null,
                Collections.emptyList() 
        );

        ImagingExam exam = new ImagingExam(
                "EX001",
                "P001",
                "CT Scan",
                System.currentTimeMillis(),
                Arrays.asList(element1, element2) 
                , null
        );

        List<ElementProcessor> processors = Arrays.asList(
                new DataIntegrityChecker(),
                new Normalizer(),
                new NoiseReducer(),
                new QualityScorer(),
                new Flagger(60)
        );

        Pipeline pipeline = new Pipeline(processors);

        Platform platform = new Platform();
        platform.addExam(exam);

        platform.processExams(pipeline);

        platform.printReports();
    }
}
