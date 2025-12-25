package GasUnit.DTO;

public class BatchUpdateBasicDataResponse {
    private int code;
    private String message;

    public BatchUpdateBasicDataResponse() {}

    public BatchUpdateBasicDataResponse(int code, String message) {
        this.code = code;
        this.message = message;
    }

    // 添加getter和setter
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}