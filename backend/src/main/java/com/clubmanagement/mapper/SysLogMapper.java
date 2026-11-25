package com.clubmanagement.mapper;

import com.clubmanagement.entity.SysLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 操作日志Mapper接口
 */
public interface SysLogMapper {

    /** 分页查询日志列表 */
    List<SysLog> findList(@Param("username") String username,
                          @Param("operationType") String operationType,
                          @Param("startTime") String startTime,
                          @Param("endTime") String endTime);

    /** 新增日志 */
    int insert(SysLog log);
}
