package com.clubmanagement.controller;

import com.clubmanagement.common.Result;
import com.clubmanagement.mapper.ActivityMapper;
import com.clubmanagement.mapper.ActivityRegistrationMapper;
import com.clubmanagement.mapper.ActivityCheckinMapper;
import com.clubmanagement.utils.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 多维度数据分析控制器
 */
@RestController
@RequestMapping("/api/analysis")
public class DataAnalysisController {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private ActivityCheckinMapper checkinMapper;

    /**
     * 获取所有分析数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        // 参与率分析
        data.put("participationByClub", activityMapper.analysisParticipationByClub());
        data.put("participationByType", activityMapper.analysisParticipationByType());
        data.put("monthlyRegAndCheckin", activityMapper.analysisMonthlyRegAndCheckin());
        // 活跃度分析
        data.put("studentRanking", activityMapper.analysisStudentRanking());
        data.put("byMajor", activityMapper.analysisByMajor());
        data.put("byGrade", activityMapper.analysisByGrade());
        // 活动效果分析
        data.put("byTimeSlot", activityMapper.analysisByTimeSlot());
        data.put("qualityAnalysis", activityMapper.analysisQuality());
        return Result.success(data);
    }

    /**
     * 导出数据分析报表
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws Exception {
        // 导出参与率分析
        List<Map<String, Object>> participationByClub = activityMapper.analysisParticipationByClub();
        String[] headers = {"社团名称", "活动数量", "总报名人次", "总名额", "参与率(%)"};
        List<String[]> data = new ArrayList<>();
        for (Map<String, Object> item : participationByClub) {
            String rate = item.get("totalSlots") != null && ((Number)item.get("totalSlots")).intValue() > 0
                ? String.format("%.1f", ((Number)item.get("totalReg")).doubleValue() / ((Number)item.get("totalSlots")).doubleValue() * 100)
                : "0.0";
            data.add(new String[]{
                String.valueOf(item.get("clubName")),
                String.valueOf(item.get("activityCount")),
                String.valueOf(item.get("totalReg")),
                String.valueOf(item.get("totalSlots")),
                rate
            });
        }
        ExcelUtils.export(response, "数据分析报表", headers, data);
    }
}
