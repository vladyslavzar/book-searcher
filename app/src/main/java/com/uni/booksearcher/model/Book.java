package com.uni.booksearcher.model;

import java.io.Serializable;

public class Book implements Serializable {
    private String id;
    private VolumeInfo volumeInfo;

    public String getId() {
        return id;
    }

    public VolumeInfo getVolumeInfo() {
        return volumeInfo;
    }
    
    // For testing and parsing
    public void setId(String id) { this.id = id; }
    public void setVolumeInfo(VolumeInfo volumeInfo) { this.volumeInfo = volumeInfo; }
}