package com.ruangong234.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruangong234.mall.dao.AdminUserMapper;
import com.ruangong234.mall.entity.AdminUser;
import com.ruangong234.mall.service.AdminUserServiceMapper;
import com.ruangong234.mall.until.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class AdminUserServiceMapperImp implements AdminUserServiceMapper{
    @Autowired
    private AdminUserMapper adminUserMapper;
    @Override
    public AdminUser login(String userName,String phone, String password) {
        String encryptedPwd = MD5Util.MD5Encode(password, "UTF-8");
        // 构造查询条件：用户名匹配 + 密码匹配 + 未锁定（locked=0）
        QueryWrapper<AdminUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("login_password", encryptedPwd)
                .eq("locked", 0);
        if (userName != null){
            queryWrapper.eq("login_user_name", userName);
            return adminUserMapper.selectOne(queryWrapper);
        }
        if (phone != null){
            queryWrapper.eq("phone", phone);
            return adminUserMapper.selectOne(queryWrapper);
        }
        return null;
    }

    @Override
    public Boolean register(String username, String password, String name, String phone) {
        String chinaRegex = "^1(3[0-9]|4[5-9]|5[0-35-9]|66|7[0-8]|8[0-9]|9[0-35-9])\\d{8}$";
        AdminUser adminUser = new AdminUser();
        adminUser.setLoginUserName(username);
        adminUser.setLoginPassword(MD5Util.MD5Encode(password, "UTF-8"));
        adminUser.setNickName(name);
        adminUser.setRole(AdminUser.Role.EMPLOYEE);
        adminUser.setLocked((byte) 0);
        adminUser.setPhone(phone);

        if (!Pattern.matches(chinaRegex, phone)){
            return false;
        }
        return adminUserMapper.insert(adminUser) > 0;
    }

    @Override
    public boolean updateName(Long loginUserId, String nickName) {
        LambdaUpdateWrapper<AdminUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AdminUser::getAdminUserId, loginUserId).set(AdminUser::getNickName, nickName);

        return adminUserMapper.update(null,updateWrapper) > 0;

    }

    @Override
    public boolean updatePassword(Long loginUserId, String originalPassword, String newPassword) {
        String originalPasswordMd5 = MD5Util.MD5Encode(originalPassword, "UTF-8");
        String newPasswordMd5 = MD5Util.MD5Encode(newPassword, "UTF-8");
        LambdaUpdateWrapper<AdminUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AdminUser::getAdminUserId, loginUserId).eq(AdminUser::getLoginPassword, originalPasswordMd5).set(AdminUser::getLoginPassword, newPasswordMd5);
        int result = adminUserMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    public List<AdminUser> getAllUsers(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        IPage<AdminUser> pageInfo = new Page<>(page, size);
        adminUserMapper.selectPage(pageInfo, null);
        return pageInfo.getRecords();
    }

    @Override
    public AdminUser getUserById(Long id) {
        return adminUserMapper.selectById(id);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        LambdaUpdateWrapper<AdminUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(AdminUser::getAdminUserId, ids);
        adminUserMapper.delete(updateWrapper);
    }

    @Override
    public boolean update(AdminUser user) {
        return adminUserMapper.updateById(user)>0;
    }
}
