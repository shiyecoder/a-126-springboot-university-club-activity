package com.clubmanagement.service;

import com.clubmanagement.common.PageResult;
import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysUser;
import com.clubmanagement.mapper.SysRoleMapper;
import com.clubmanagement.mapper.SysUserMapper;
import com.clubmanagement.utils.JwtUtils;
import com.clubmanagement.utils.PasswordUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务类
 * 处理用户相关的业务逻辑
 */
@Service
public class SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，包含token和用户信息
     */
    public Result<Map<String, Object>> login(String username, String password) {
        // 查询用户
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        // 验证密码
        if (!PasswordUtils.matches(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        // 检查状态
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        // 获取角色信息
        com.clubmanagement.entity.SysRole role = sysRoleMapper.findByUserId(user.getId());
        String roleCode = role != null ? role.getRoleCode() : "";

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roleCode);

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        user.setPassword(null); // 不返回密码
        data.put("user", user);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册（学生角色）
     * @param user 用户信息
     * @return 注册结果
     */
    @Transactional
    public Result<Void> register(SysUser user) {
        // 检查用户名是否已存在
        SysUser exists = sysUserMapper.findByUsername(user.getUsername());
        if (exists != null) {
            return Result.error("用户名已存在");
        }
        // 密码加密
        user.setPassword(PasswordUtils.encrypt(user.getPassword()));
        user.setStatus(1);
        // 插入用户
        sysUserMapper.insert(user);
        // 分配学生角色（roleId=4）
        sysRoleMapper.insertUserRole(user.getId(), 4L);
        return Result.success();
    }

    /**
     * 分页查询用户列表
     */
    public PageResult<SysUser> findList(Integer pageNum, Integer pageSize,
                                         String username, String name, Long roleId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, name, roleId, status);
        // 隐藏密码
        list.forEach(u -> u.setPassword(null));
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询用户
     */
    public SysUser findById(Long id) {
        SysUser user = sysUserMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     */
    @Transactional
    public Result<Void> add(SysUser user) {
        // 检查用户名是否已存在
        SysUser exists = sysUserMapper.findByUsername(user.getUsername());
        if (exists != null) {
            return Result.error("用户名已存在");
        }
        // 密码加密
        user.setPassword(PasswordUtils.encrypt(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);
        // 分配角色
        if (user.getRoleId() != null) {
            sysRoleMapper.insertUserRole(user.getId(), user.getRoleId());
        }
        return Result.success();
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public Result<Void> update(SysUser user) {
        sysUserMapper.update(user);
        // 如果角色有变更则更新角色
        if (user.getRoleId() != null) {
            sysRoleMapper.deleteUserRole(user.getId());
            sysRoleMapper.insertUserRole(user.getId(), user.getRoleId());
        }
        return Result.success();
    }

    /**
     * 删除用户
     */
    public Result<Void> delete(Long id) {
        sysUserMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 修改密码
     */
    public Result<Void> updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!PasswordUtils.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        sysUserMapper.updatePassword(userId, PasswordUtils.encrypt(newPassword));
        return Result.success();
    }

    /**
     * 管理员重置密码
     */
    public Result<Void> resetPassword(Long userId, String newPassword) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        sysUserMapper.updatePassword(userId, PasswordUtils.encrypt(newPassword));
        return Result.success();
    }

    /**
     * 更新头像
     */
    public Result<String> updateAvatar(Long userId, String avatar) {
        sysUserMapper.updateAvatar(userId, avatar);
        return Result.success("上传成功", avatar);
    }

    /**
     * 获取当前用户信息
     */
    public Result<SysUser> getCurrentUser(Long userId) {
        SysUser user = sysUserMapper.findById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 查询社团负责人列表（下拉选择用）
     */
    public List<SysUser> findClubLeaders() {
        List<SysUser> list = sysUserMapper.findClubLeaders();
        list.forEach(u -> u.setPassword(null));
        return list;
    }

    /**
     * 分页查询学生列表
     */
    public PageResult<SysUser> findStudents(Integer pageNum, Integer pageSize,
                                             String studentNo, String name, String grade, String major) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findStudents(studentNo, name, grade, major);
        list.forEach(u -> u.setPassword(null));
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    public SysUser findByUsername(String username) {
        SysUser user = sysUserMapper.findByUsername(username);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    public SysUser findByStudentNo(String studentNo) {
        SysUser user = sysUserMapper.findByStudentNo(studentNo);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    public int countStudents() {
        return sysUserMapper.countStudents();
    }
}
