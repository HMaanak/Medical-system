package processors;

import java.util.List;
import composite.ImagingExam;
import composite.Element;

public class Pipeline {

    private List<ElementProcessor> steps;

    public Pipeline(List<ElementProcessor> steps) {
        this.steps = steps;
    }
    
    public void execute(ImagingExam exam){
         for (ElementProcessor processor : steps) {
            for (Element root : exam.getElements()) {
                boolean shouldContinue = root.accept(processor, exam);
                if (!shouldContinue) {
                    return;
                }
            }
            if (exam.hasFailed()) {
                return;
            }
        }

    }
}
