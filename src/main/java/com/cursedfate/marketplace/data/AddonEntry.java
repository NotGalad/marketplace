package com.cursedfate.marketplace.data;

import java.util.List;

/**
 * Represents an addon entry in the marketplace registry.
 */
public class AddonEntry {
    private String id;
    private String name;
    private String author;
    private String description;
    private int curseforgeProjectId;
    private String curseforgeSlug;
    private String thumbnailUrl;
    private String latestVersion;
    private String updatedDate;
    private int downloadCount;
    private String downloadUrl;
    private String fileName;
    private String fileSize;
    
    public AddonEntry() {}
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getCurseforgeProjectId() { return curseforgeProjectId; }
    public void setCurseforgeProjectId(int curseforgeProjectId) { this.curseforgeProjectId = curseforgeProjectId; }
    
    public String getCurseforgeSlug() { return curseforgeSlug; }
    public void setCurseforgeSlug(String curseforgeSlug) { this.curseforgeSlug = curseforgeSlug; }
    
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    
    public String getLatestVersion() { return latestVersion; }
    public void setLatestVersion(String latestVersion) { this.latestVersion = latestVersion; }
    
    public String getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(String updatedDate) { this.updatedDate = updatedDate; }
    
    public int getDownloadCount() { return downloadCount; }
    public void setDownloadCount(int downloadCount) { this.downloadCount = downloadCount; }
    
    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFileSize() { return fileSize; }
    public void setFileSize(String fileSize) { this.fileSize = fileSize; }
}
