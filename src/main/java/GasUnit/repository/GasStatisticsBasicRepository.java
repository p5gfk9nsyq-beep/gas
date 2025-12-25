package GasUnit.repository;

import GasUnit.entity.GasStatisticsBasic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GasStatisticsBasicRepository extends JpaRepository<GasStatisticsBasic, String> {

    // 根据统计类型查询
    List<GasStatisticsBasic> findByStatisticsType(String statisticsType);

    // 查询所有管道数据并计算总和
    @Query("SELECT g FROM GasStatisticsBasic g WHERE g.statisticsType = 'pipeline'")
    List<GasStatisticsBasic> findAllPipelines();

    // 查询所有站场数据
    @Query("SELECT g FROM GasStatisticsBasic g WHERE g.statisticsType = 'station'")
    List<GasStatisticsBasic> findAllStations();

    // 查询所有设施数据
    @Query("SELECT g FROM GasStatisticsBasic g WHERE g.statisticsType = 'facility'")
    List<GasStatisticsBasic> findAllFacilities();

    // 计算管道总长度
    @Query("SELECT COALESCE(SUM(g.value), 0) FROM GasStatisticsBasic g WHERE g.statisticsType = 'pipelineTotal'")
    Double getPipelineTotal();

    // 计算站场总数
    @Query("SELECT COALESCE(SUM(g.value), 0) FROM GasStatisticsBasic g WHERE g.statisticsType = 'station'")
    Double getStationTotal();

    @Query("SELECT g FROM GasStatisticsBasic g WHERE g.statisticsType = 'SEALED_SPACE'")
    List<GasStatisticsBasic> findAllSealedSpaces();

    @Query("SELECT COALESCE(SUM(g.value), 0) FROM GasStatisticsBasic g WHERE g.statisticsType = 'SEALED_SPACE'")
    Double getSealedSpaceTotal();

    // 根据统计名称查找记录
    Optional<GasStatisticsBasic> findByStatisticsName(String statisticsName);

    // 根据统计类型和名称查找记录
    Optional<GasStatisticsBasic> findByStatisticsTypeAndStatisticsName(String statisticsType, String statisticsName);

    // 查找所有指定统计类型的记录
    List<GasStatisticsBasic> findAllByStatisticsType(String statisticsType);


}