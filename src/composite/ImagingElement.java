package composite;

import java.util.List;
import java.util.Map;

import processors.ElementProcessor;

public class ImagingElement implements Element{
    private String elementId;
    private byte[] rawData;
    private Map<String,Object> metaData;
    private List<Element> children;
    private double qualityScore = 0;
    

    public ImagingElement(String elementId, byte[] rawData, Map<String, Object> metaData, List<Element> children) {
        this.elementId = elementId;
        this.rawData = rawData;
        this.metaData = metaData;
        this.children = children;
    }

  @Override
    public boolean accept(ElementProcessor processor, ImagingExam exam) {
        boolean shouldContinue = processor.process(this, exam);

        if (!shouldContinue) {
            return false; 
        }

        for (Element child : children) {
            if (!child.accept(processor, exam)) {
                return false; 
            }
        }

        return true; 
    }


    @Override
    public List<Element> getChildren() {
        return children;
    }

    public double getQualityScore(){
        return qualityScore;
    }

    public void setQualityScore(double qualityScore){
        this.qualityScore = qualityScore;
    }

    public String getElementId() {
        return elementId;
    }

    public byte[] getRawData() {
        return rawData;
    }

    public Map<String, Object> getMetaData() {
        return metaData;
    }


    
    
}
