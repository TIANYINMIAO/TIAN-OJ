package com.mapper;

import com.pojo.Role;
import org.apache.ibatis.annotations.*;

/**
 * 角色数据访问层接口
 */
@Mapper
public interface RoleMapper {
    
    /**
     * 根据角色代码查找角色
     * @param roleCode 角色代码
     * @return 角色对象，不存在则返回null
     */
    @Select("SELECT * FROM roles WHERE role_code = #{roleCode}")
    Role findByRoleCode(@Param("roleCode") String roleCode);
}