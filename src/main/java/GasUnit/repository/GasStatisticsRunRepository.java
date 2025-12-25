package GasUnit.repository;

import GasUnit.entity.GasStatisticsRun;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GasStatisticsRunRepository extends JpaRepository<GasStatisticsRun, String> {

    // 根据数据类型查询
    List<GasStatisticsRun> findByDataType(String dataType);

    // 使用正确的实体类 GasStatisticsRun
    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = 'gas_usage'")
    List<GasStatisticsRun> findAllGasUsage();

    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = 'exception'")
    List<GasStatisticsRun> findAllException();

    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = 'monitoring'")
    List<GasStatisticsRun> findAllMonitoring();

    // 删除不相关的方法（因为实体类中没有这些字段）
    // 或者根据实际需求修改为使用 dataType 字段

    // 根据数据类型排序查询
    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = :dataType ORDER BY g.year, g.month")
    List<GasStatisticsRun> findByDataTypeOrdered(@Param("dataType") String dataType);

    // 根据dataName查找记录
    Optional<GasStatisticsRun> findByDataName(String dataName);

    // 添加正确的方法
    Optional<GasStatisticsRun> findByDataTypeAndDataName(String dataType, String dataName);


    // 根据RUN_ID查询
    Optional<GasStatisticsRun> findByRunId(String runId);

    // 添加批量查询方法
    List<GasStatisticsRun> findAllByRunIdIn(List<String> runIds);

    // 根据数据类型、年份、月份和数据名称查询（用于输销气量-按年月）
    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = :dataType AND g.year = :year AND g.month = :month AND g.dataName = :dataName")
    Optional<GasStatisticsRun> findByDataTypeAndYearAndMonthAndDataName(
            @Param("dataType") String dataType,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("dataName") String dataName);

    // 根据数据类型、年份（月份为空）和数据名称查询（用于输销气量-按年累计）
    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = :dataType AND g.year = :year AND g.month IS NULL AND g.dataName = :dataName")
    Optional<GasStatisticsRun> findByDataTypeAndYearAndMonthIsNullAndDataName(
            @Param("dataType") String dataType,
            @Param("year") Integer year,
            @Param("dataName") String dataName);

    // 根据数据类型（年份和月份为空）和数据名称查询（用于其他类型）
    @Query("SELECT g FROM GasStatisticsRun g WHERE g.dataType = :dataType AND g.year IS NULL AND g.month IS NULL AND g.dataName = :dataName")
    Optional<GasStatisticsRun> findByDataTypeAndYearIsNullAndMonthIsNullAndDataName(
            @Param("dataType") String dataType,
            @Param("dataName") String dataName);


}