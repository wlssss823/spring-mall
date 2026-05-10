package com.ruangong234.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("tb_admin_user")
public class AdminUser {

    /**
     * 管理员id
     */
    @TableId(type = IdType.AUTO)
    private Long adminUserId;

    /**
     * 管理员登陆名称
     */
    private String loginUserName;

    /**
     * 管理员登陆密码
     */
    private String loginPassword;

    /**
     * 管理员显示昵称
     */
    private String nickName;

    /**
     * 是否锁定 0未锁定 1已锁定无法登陆
     */
    private Byte locked;
    /**
     * 角色
     */
    private Role role;
    /**
     * 手机号
     */
    private String phone;



    // 角色枚举（与数据库 ENUM 对应）
    public enum Role {
        ADMIN, EMPLOYEE
    }
}

