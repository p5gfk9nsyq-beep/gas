package GasUnit.DTO;

import java.math.BigDecimal;

public class UpdateBasicDataRequest {
    private String basicId;
    private BigDecimal value;

    // 构造方法
    public UpdateBasicDataRequest() {}

    public UpdateBasicDataRequest(String basicId, BigDecimal value) {
        this.basicId = basicId;
        this.value = value;
    }

    // Getter和Setter
    public String getBasicId() { return basicId; }
    public void setBasicId(String basicId) { this.basicId = basicId; }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
}