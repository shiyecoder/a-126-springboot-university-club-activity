package com.clubmanagement.controller;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysUser;
import com.clubmanagement.service.SysUserService;
import com.clubmanagement.utils.ExcelUtils;
import com.clubmanagement.utils.PasswordUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status) {
        return Result.success(sysUserService.findList(pageNum, pageSize, username, name, roleId, status));
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.findById(id));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public Result<SysUser> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return sysUserService.getCurrentUser(userId);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        return sysUserService.add(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        return sysUserService.update(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return sysUserService.delete(id);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        return sysUserService.updatePassword(userId, oldPassword, newPassword);
    }

    /**
     * 管理员重置用户密码
     */
    @PutMapping("/reset-password/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        return sysUserService.resetPassword(id, "123456");
    }

    /**
     * 更新头像
     */
    @PutMapping("/avatar")
    public Result<String> updateAvatar(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String avatar = params.get("avatar");
        return sysUserService.updateAvatar(userId, avatar);
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @RequestBody SysUser user) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        return sysUserService.update(user);
    }

    /**
     * 查询社团负责人列表（下拉选择用）
     */
    @GetMapping("/leaders")
    public Result<List<SysUser>> getClubLeaders() {
        return Result.success(sysUserService.findClubLeaders());
    }

    /**
     * 分页查询学生列表
     */
    @GetMapping("/students")
    public Result<PageResult<SysUser>> students(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String major) {
        return Result.success(sysUserService.findStudents(pageNum, pageSize, studentNo, name, grade, major));
    }

    /**
     * 导出学生信息Excel
     */
    @GetMapping("/students/export")
    public void exportStudents(HttpServletResponse response) throws Exception {
        List<SysUser> students = sysUserService.findStudents(1, 10000, null, null, null, null).getList();
        String[] headers = {"学号", "姓名", "性别", "年级", "专业", "手机号", "邮箱"};
        List<String[]> data = new ArrayList<>();
        for (SysUser s : students) {
            data.add(new String[]{
                    s.getStudentNo(),
                    s.getName(),
                    s.getGender() != null && s.getGender() == 1 ? "男" : "女",
                    s.getGrade(),
                    s.getMajor(),
                    s.getPhone(),
                    s.getEmail()
            });
        }
        ExcelUtils.export(response, "学生信息", headers, data);
    }

    /**
     * 下载学生导入模板
     */
    @GetMapping("/students/template")
    public void downloadStudentTemplate(HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("学生导入模板");
        String[] headers = {"学号", "姓名", "性别(男/女)", "年级", "专业", "手机号"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
            sheet.setColumnWidth(i, 18 * 256);
        }

        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("2025001001");
        row1.createCell(1).setCellValue("测试学生甲");
        row1.createCell(2).setCellValue("男");
        row1.createCell(3).setCellValue("2025级");
        row1.createCell(4).setCellValue("计算机科学与技术");
        row1.createCell(5).setCellValue("13800138001");

        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("2025001002");
        row2.createCell(1).setCellValue("测试学生乙");
        row2.createCell(2).setCellValue("女");
        row2.createCell(3).setCellValue("2025级");
        row2.createCell(4).setCellValue("软件工程");
        row2.createCell(5).setCellValue("13800138002");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder.encode("学生导入模板", "UTF-8") + ".xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 批量导入学生数据
     */
    @PostMapping("/students/import")
    public Result<String> importStudents(@RequestParam("file") MultipartFile file) {
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            int success = 0;
            int fail = 0;
            int skip = 0;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String studentNo = getCellStr(row, 0);
                    String name = getCellStr(row, 1);
                    String genderText = getCellStr(row, 2);
                    String grade = getCellStr(row, 3);
                    String major = getCellStr(row, 4);
                    String phone = getCellStr(row, 5);

                    if (studentNo.isEmpty() || name.isEmpty() || grade.isEmpty() || major.isEmpty()) {
                        fail++;
                        continue;
                    }
                    if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
                        fail++;
                        continue;
                    }
                    if (sysUserService.findByUsername(studentNo) != null || sysUserService.findByStudentNo(studentNo) != null) {
                        skip++;
                        continue;
                    }

                    SysUser user = new SysUser();
                    user.setStudentNo(studentNo);
                    user.setName(name);
                    user.setUsername(studentNo);
                    user.setGender(parseGender(genderText));
                    user.setGrade(grade);
                    user.setMajor(major);
                    user.setPhone(phone);
                    user.setPassword(PasswordUtils.encrypt("123456"));
                    user.setRoleId(4L); // 学生角色
                    user.setStatus(1);
                    sysUserService.add(user);
                    success++;
                } catch (Exception e) {
                    fail++;
                }
            }
            workbook.close();
            return Result.success("导入完成，成功" + success + "条，跳过重复" + skip + "条，失败" + fail + "条");
        } catch (Exception e) {
            return Result.error("导入失败：" + e.getMessage());
        }
    }

    private String getCellStr(Row row, int idx) {
        Cell cell = row.getCell(idx);
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    private Integer parseGender(String genderText) {
        if ("男".equals(genderText) || "1".equals(genderText)) {
            return 1;
        }
        return 0;
    }
}
