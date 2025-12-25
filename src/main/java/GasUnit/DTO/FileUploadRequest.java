package GasUnit.DTO;

import org.springframework.web.multipart.MultipartFile;

public class FileUploadRequest {
    private MultipartFile file;
    private Boolean updateExisting;

    public FileUploadRequest() {}

    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }

    public Boolean getUpdateExisting() { return updateExisting; }
    public void setUpdateExisting(Boolean updateExisting) { this.updateExisting = updateExisting; }
}