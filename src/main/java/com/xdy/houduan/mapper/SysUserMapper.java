package com.xdy.houduan.mapper;

import com.xdy.houduan.model.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserMapper {

    @Select("SELECT * FROM t_user WHERE account = #{account}")
    SysUser findByAccount(@Param("account") String account);

    @Select("SELECT r.role FROM t_role r " +
            "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<String> findRolesByUserId(@Param("userId") Integer userId);

    @Select("SELECT * FROM t_user WHERE id = #{id}")
    SysUser findById(@Param("id") Integer id);

    @Insert("INSERT INTO t_user (username, account, password, active) VALUES (#{username}, #{account}, #{password}, #{active})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("UPDATE t_user SET username=#{username}, account=#{account}, active=#{active} WHERE id=#{id}")
    int update(SysUser user);

    @Update("UPDATE t_user SET password=#{password} WHERE id=#{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    @Delete("DELETE FROM t_user WHERE id=#{id}")
    int deleteById(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM t_user")
    long count();

    @Select("SELECT u.*, GROUP_CONCAT(r.role) as roles FROM t_user u " +
            "LEFT JOIN t_user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN t_role r ON ur.role_id = r.id " +
            "GROUP BY u.id")
    @Results(id = "userWithRoles", value = {
            @Result(property = "roles", column = "roles",
                    typeHandler = com.xdy.houduan.config.StringListTypeHandler.class)
    })
    List<SysUser> findAll();
}
