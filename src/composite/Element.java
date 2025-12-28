package composite;

import java.util.List;

import processors.ElementProcessor;

public interface Element {
    List<Element> getChildren();
    boolean accept(ElementProcessor processor,ImagingExam exam);
}
