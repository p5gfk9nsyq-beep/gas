package GasUnit.DTO;

public class UpdateBasicDataResponse {
    private Integer code;
    private String msg;
    private Object data;

    // 构造方法
    public UpdateBasicDataResponse() {
        this.code = 0;
        this.msg = "成功";
    }

    public UpdateBasicDataResponse(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public UpdateBasicDataResponse(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // Getter和Setter
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}