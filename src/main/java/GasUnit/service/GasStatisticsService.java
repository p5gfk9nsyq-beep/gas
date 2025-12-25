package GasUnit.service;

import GasUnit.DTO.*;
//import com.example.demo.DTO.*;
import GasUnit.entity.GasStatisticsBasic;
import GasUnit.repository.GasStatisticsBasicRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;
@Service
public class GasStatisticsService {

    @Autowired
    private GasStatisticsBasicRepository repository;



    public BasicDataResponse getBasicData() {
        BasicDataResponse response = new BasicDataResponse();
        BasicDataResponse.DataDTO dataDTO = new BasicDataResponse.DataDTO();

        // 获取管道数据
        List<GasStatisticsBasic> pipelineEntities = repository.findAllPipelines();
        List<PipelineDTO> pipelineDTOs = pipelineEntities.stream()
                .map(this::convertToPipelineDTO)
                .collect(Collectors.toList());
        BigDecimal pipelineTotal = BigDecimal.valueOf(repository.getPipelineTotal());
        BasicDataResponse.PipelineData pipelineData =
                new BasicDataResponse.PipelineData(pipelineDTOs, pipelineTotal, "公里");

        // 获取站场数据
        List<GasStatisticsBasic> stationEntities = repository.findAllStations();
        List<StationDTO> stationDTOs = stationEntities.stream()
                .map(this::convertToStationDTO)
                .collect(Collectors.toList());
        BigDecimal stationTotal = BigDecimal.valueOf(repository.getStationTotal());
        BasicDataResponse.StationData stationData =
                new BasicDataResponse.StationData(stationDTOs, stationTotal, "座");

        // 获取设施数据
        List<GasStatisticsBasic> facilityEntities = repository.findAllFacilities();
        List<FacilityDTO> facilityDTOs = facilityEntities.stream()
                .map(this::convertToFacilityDTO)
                .collect(Collectors.toList());
        BasicDataResponse.FacilityData facilityData =
                new BasicDataResponse.FacilityData(facilityDTOs);

//        // 获取密闭空间数据
//        List<GasStatisticsBasic> sealedSpaceEntities = repository.findAllSealedSpaces();
//        List<SealedSpaceDTO> sealedSpaceDTOs = sealedSpaceEntities.stream()
//                .map(this::convertToSealedSpaceDTO)
//                .collect(Collectors.toList());
//// 这行代码现在可以正常使用了
//        BigDecimal sealedSpaceTotal = BigDecimal.valueOf(repository.getSealedSpaceTotal());
//        BasicDataResponse.SealedSpaceData sealedSpaceData =
//                new BasicDataResponse.SealedSpaceData(sealedSpaceDTOs, sealedSpaceTotal, "万处");

        dataDTO.setPipelines(pipelineData);
        dataDTO.setStations(stationData);
        dataDTO.setFacilities(facilityData);
//        dataDTO.setSealedSpace(sealedSpaceData);

        response.setData(dataDTO);
        return response;
    }

    private PipelineDTO convertToPipelineDTO(GasStatisticsBasic entity) {
        return new PipelineDTO(
                entity.getBasicId(),
                entity.getStatisticsType(),
                entity.getStatisticsName(),
                entity.getPipelineType(),
                entity.getValue(),
                entity.getUnitName()
        );
    }

    private StationDTO convertToStationDTO(GasStatisticsBasic entity) {
        return new StationDTO(
                entity.getBasicId(),
                entity.getStatisticsType(),
                entity.getStatisticsName(),
                entity.getValue(),
                entity.getUnitName()
        );
    }

    private FacilityDTO convertToFacilityDTO(GasStatisticsBasic entity) {
        return new FacilityDTO(
                entity.getBasicId(),
                entity.getStatisticsType(),
                entity.getStatisticsName(),
                entity.getValue(),
                entity.getUnitName()
        );
    }
//    private SealedSpaceDTO convertToSealedSpaceDTO(GasStatisticsBasic entity) {
//        return new SealedSpaceDTO(
//                entity.getBasicId(),
//                entity.getStatisticsType(),
//                entity.getStatisticsName(),
//                entity.getValue(),
//                entity.getUnitName()
//        );
//    }
public UpdateBasicDataResponse updateBasicData(UpdateBasicDataRequest request) {
    try {
        UpdateResult result = updateSingleRecord(request.getBasicId(), request.getValue());

        if (result.isSuccess()) {
            return new UpdateBasicDataResponse(0, "更新成功");
        } else {
            return new UpdateBasicDataResponse(1, result.getErrorMessage());
        }
    } catch (Exception e) {
        return new UpdateBasicDataResponse(2, "更新失败: " + e.getMessage());
    }
}

    /**
     * 批量更新基础数据
     */
    @Transactional
    public BatchUpdateBasicDataResponse updateBatchBasicData(BatchUpdateBasicDataRequest request) {
        try {
            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMessages = new StringBuilder();

            // 1. 更新管道数据
            if (request.getPipelines() != null) {
                for (BatchUpdateBasicDataRequest.PipelineItem item : request.getPipelines()) {
                    UpdateResult result = updateSingleRecord(item.getBasicId(), item.getValue());
                    if (result.isSuccess()) {
                        successCount++;
                    } else {
                        failCount++;
                        errorMessages.append(result.getErrorMessage()).append("; ");
                    }
                }
            }

            // 2. 更新站场数据
            if (request.getStations() != null) {
                for (BatchUpdateBasicDataRequest.StationItem item : request.getStations()) {
                    UpdateResult result = updateSingleRecord(item.getBasicId(), item.getValue());
                    if (result.isSuccess()) {
                        successCount++;
                    } else {
                        failCount++;
                        errorMessages.append(result.getErrorMessage()).append("; ");
                    }
                }
            }

            // 3. 更新设施数据
            if (request.getFacilities() != null) {
                for (BatchUpdateBasicDataRequest.FacilityItem item : request.getFacilities()) {
                    UpdateResult result = updateSingleRecord(item.getBasicId(), item.getValue());
                    if (result.isSuccess()) {
                        successCount++;
                    } else {
                        failCount++;
                        errorMessages.append(result.getErrorMessage()).append("; ");
                    }
                }
            }

            // 返回批量更新结果
            String message = String.format("批量更新完成。成功：%d条，失败：%d条。", successCount, failCount);
            if (failCount > 0) {
                message += " 失败详情：" + errorMessages.toString();
            }

            return new BatchUpdateBasicDataResponse(
                    failCount == 0 ? 0 : 1,  // 如果没有失败，返回0；有失败返回1
                    message
            );

        } catch (Exception e) {
            // 记录详细错误日志
            e.printStackTrace();
            return new BatchUpdateBasicDataResponse(2, "批量更新失败: " + e.getMessage());
        }
    }
    /**
     * 更新单条记录的辅助方法
     */
    private UpdateResult updateSingleRecord(String basicId, BigDecimal value) {
        try {
            if (basicId == null || basicId.trim().isEmpty()) {
                return UpdateResult.fail("basicId为空");
            }

            Optional<GasStatisticsBasic> optionalEntity = repository.findById(basicId);
            if (!optionalEntity.isPresent()) {
                return UpdateResult.fail("未找到basicId为 " + basicId + " 的记录");
            }

            // 更新数据
            GasStatisticsBasic entity = optionalEntity.get();
            entity.setValue(value);
            repository.save(entity);

            return UpdateResult.success();

        } catch (Exception e) {
            return UpdateResult.fail("更新basicId为 " + basicId + " 时失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新的辅助类
     */
    private static class UpdateResult {
        private boolean success;
        private String errorMessage;

        public static UpdateResult success() {
            UpdateResult result = new UpdateResult();
            result.success = true;
            return result;
        }

        public static UpdateResult fail(String errorMessage) {
            UpdateResult result = new UpdateResult();
            result.success = false;
            result.errorMessage = errorMessage;
            return result;
        }

        public boolean isSuccess() { return success; }
        public String getErrorMessage() { return errorMessage; }
    }
}