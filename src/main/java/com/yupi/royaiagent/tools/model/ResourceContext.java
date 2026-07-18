package com.yupi.royaiagent.tools.model;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Data
public class ResourceContext {

    private final List<ImageInfo> images =  new ArrayList<>();

    public void addImage(ImageInfo imageInfo){
        images.add(imageInfo);
    }

    public List<ImageInfo> getImages() {
        return images;
    }

    public void clearImages(){
        images.clear();
    }


}
