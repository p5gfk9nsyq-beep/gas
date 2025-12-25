package GasUnit.DTO;

public class ImportDataRequest {
    private String filePath; // 文件路径或文件名
    private Boolean updateExisting; // 是否更新已存在的数据

    public ImportDataRequest() {}

    public ImportDataRequest(String filePath, Boolean updateExisting) {
        this.filePath = filePath;
        this.updateExisting = updateExisting;
    }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Boolean getUpdateExisting() { return updateExisting; }
    public void setUpdateExisting(Boolean updateExisting) { this.updateExisting = updateExisting; }
}