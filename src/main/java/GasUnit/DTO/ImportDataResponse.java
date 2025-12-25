package GasUnit.DTO;

import java.util.List;

public class ImportDataResponse {
    private Integer code;
    private String msg;
    private ImportResult data;

    public ImportDataResponse() {
        this.code = 0;
        this.msg = "成功";
    }

    public ImportDataResponse(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ImportDataResponse(Integer code, String msg, ImportResult data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // Getter和Setter
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }

    public ImportResult getData() { return data; }
    public void setData(ImportResult data) { this.data = data; }

    // 导入结果内部类
    public static class ImportResult {
        private Integer totalCount;
        private Integer successCount;
        private Integer failCount;
        private List<ImportDetail> details;

        public ImportResult() {}

        public ImportResult(Integer totalCount, Integer successCount, Integer failCount, List<ImportDetail> details) {
            this.totalCount = totalCount;
            this.successCount = successCount;
            this.failCount = failCount;
            this.details = details;
        }

        // Getter和Setter
        public Integer getTotalCount() { return totalCount; }
        public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }

        public Integer getSuccessCount() { return successCount; }
        public void setSuccessCount(Integer successCount) { this.successCount = successCount; }

        public Integer getFailCount() { return failCount; }
        public void setFailCount(Integer failCount) { this.failCount = failCount; }

        public List<ImportDetail> getDetails() { return details; }
        public void setDetails(List<ImportDetail> details) { this.details = details; }
    }

    // 导入详情内部类
    public static class ImportDetail {
        private Integer rowNumber;
        private String content;
        private String value;
        private String unit;
        private String status;
        private String message;

        public ImportDetail() {}

        public ImportDetail(Integer rowNumber, String content, String value, String unit, String status, String message) {
            this.rowNumber = rowNumber;
            this.content = content;
            this.value = value;
            this.unit = unit;
            this.status = status;
            this.message = message;
        }

        // Getter和Setter
        public Integer getRowNumber() { return rowNumber; }
        public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}