package com.imagemanager.filter;

import javafx.scene.image.Image;


public interface ImageFilter {


    Image apply(Image image);


    String getName();
}
