package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.entity.SysLog;
import com.clubmanagement.mapper.SysLogMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务类
 */
@Service
public class SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    /**
     * 分页查询日志列表
     */
    public PageResult<SysLog> findList(Integer pageNum, Integer pageSize,
                                        String username, String operationType,
                                        String startTime, String endTime) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysLog> list = sysLogMapper.findList(username, operationType, startTime, endTime);
        PageInfo<SysLog> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 记录操作日志
     */
    public void addLog(String username, String operatorName, String operationType,
                       String content, String ipAddress) {
        SysLog log = new SysLog();
        log.setUsername(username);
        log.setOperatorName(operatorName);
        log.setOperationType(operationType);
        log.setContent(content);
        log.setIpAddress(ipAddress);
        sysLogMapper.insert(log);
    }
}
