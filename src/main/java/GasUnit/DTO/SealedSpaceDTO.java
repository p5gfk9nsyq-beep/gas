package GasUnit.DTO;

import java.math.BigDecimal;

public class SealedSpaceDTO {
    private BigDecimal totalCount;
    private BigDecimal density;
    private String unit;

    // 构造方法
    public SealedSpaceDTO() {}

    public SealedSpaceDTO(BigDecimal totalCount, BigDecimal density, String unit) {
        this.totalCount = totalCount;
        this.density = density;
        this.unit = unit;
    }

    // Getter和Setter
    public BigDecimal getTotalCount() { return totalCount; }
    public void setTotalCount(BigDecimal totalCount) { this.totalCount = totalCount; }

    public BigDecimal getDensity() { return density; }
    public void setDensity(BigDecimal density) { this.density = density; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}