package processors;

import composite.ImagingElement;
import composite.ImagingExam;

public interface ElementProcessor {
    boolean process(ImagingElement element,ImagingExam exam);
}
