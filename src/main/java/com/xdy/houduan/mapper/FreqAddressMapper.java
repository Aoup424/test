package com.xdy.houduan.mapper;

import com.xdy.houduan.model.FreqAddress;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FreqAddressMapper {

    @Select("SELECT * FROM t_freq_address WHERE user_id = #{userId} ORDER BY is_default DESC, created_at DESC")
    List<FreqAddress> findByUserId(Integer userId);

    @Select("SELECT * FROM t_freq_address WHERE id = #{id}")
    FreqAddress findById(Integer id);

    @Insert("INSERT INTO t_freq_address(user_id, receiver_name, receiver_phone, address, is_default) " +
            "VALUES(#{userId}, #{receiverName}, #{receiverPhone}, #{address}, #{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FreqAddress addr);

    @Update("UPDATE t_freq_address SET receiver_name=#{receiverName}, receiver_phone=#{receiverPhone}, " +
            "address=#{address}, is_default=#{isDefault} WHERE id=#{id} AND user_id=#{userId}")
    int update(FreqAddress addr);

    @Delete("DELETE FROM t_freq_address WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    @Update("UPDATE t_freq_address SET is_default = 0 WHERE user_id = #{userId}")
    int clearDefault(Integer userId);

    @Update("UPDATE t_freq_address SET is_default = 1 WHERE id = #{id} AND user_id = #{userId}")
    int setDefault(@Param("id") Integer id, @Param("userId") Integer userId);
}
