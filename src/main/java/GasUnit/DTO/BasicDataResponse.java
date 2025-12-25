package GasUnit.DTO;

import java.util.List;
import java.math.BigDecimal;

public class BasicDataResponse {
    private Integer code;
    private DataDTO data;
    private String msg;

    // 内部DataDTO类
    public static class DataDTO {
        private PipelineData pipelines;
        private StationData stations;
        private FacilityData facilities;
        private SealedSpaceDTO sealedSpace;

        // Getter和Setter
        public PipelineData getPipelines() { return pipelines; }
        public void setPipelines(PipelineData pipelines) { this.pipelines = pipelines; }

        public StationData getStations() { return stations; }
        public void setStations(StationData stations) { this.stations = stations; }

        public FacilityData getFacilities() { return facilities; }
        public void setFacilities(FacilityData facilities) { this.facilities = facilities; }

        public SealedSpaceDTO getSealedSpace() { return sealedSpace; }
//        public void setSealedSpace(BasicDataResponse.SealedSpaceData sealedSpace) { this.sealedSpace = sealedSpace; }
    }

    // 管道数据包装类
    public static class PipelineData {
        private List<PipelineDTO> items;
        private BigDecimal total;
        private String unit;

        public PipelineData(List<PipelineDTO> items, BigDecimal total, String unit) {
            this.items = items;
            this.total = total;
            this.unit = unit;
        }

        // Getter和Setter
        public List<PipelineDTO> getItems() { return items; }
        public void setItems(List<PipelineDTO> items) { this.items = items; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
    }

    // 站场数据包装类
    public static class StationData {
        private List<StationDTO> items;
        private BigDecimal total;
        private String unit;

        public StationData(List<StationDTO> items, BigDecimal total, String unit) {
            this.items = items;
            this.total = total;
            this.unit = unit;
        }

        // Getter和Setter
        public List<StationDTO> getItems() { return items; }
        public void setItems(List<StationDTO> items) { this.items = items; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
    }

    // 设施数据包装类
    public static class FacilityData {
        private List<FacilityDTO> items;

        public FacilityData(List<FacilityDTO> items) {
            this.items = items;
        }

        // Getter和Setter
        public List<FacilityDTO> getItems() { return items; }
        public void setItems(List<FacilityDTO> items) { this.items = items; }
    }

    // 构造方法
    public BasicDataResponse() {
        this.code = 0;
        this.msg = "成功";
    }

    public BasicDataResponse(Integer code, DataDTO data, String msg) {
        this.code = code;
        this.data = data;
        this.msg = msg;
    }

    // Getter和Setter
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }

    public DataDTO getData() { return data; }
    public void setData(DataDTO data) { this.data = data; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}