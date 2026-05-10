package com.ruangong234.mall.service;

import com.ruangong234.mall.entity.AdminUser;

import java.util.List;

public interface AdminUserServiceMapper {
    AdminUser login(String userName,String phone, String password);
    Boolean register(String username, String password, String name, String phone);
    boolean updateName(Long loginUserId, String nickName);
    boolean updatePassword(Long loginUserId, String originalPassword, String newPassword);
    List<AdminUser> getAllUsers(Integer page, Integer size);
    AdminUser getUserById(Long id);
    void deleteByIds(List<Long> ids);

    boolean update(AdminUser user);
}
