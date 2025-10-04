package com.sky.mapper;

import com.sky.annontation.AutoFill;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);
    //添加员工
    @AutoFill(value = OperationType.INSERT)
    void insertEmployee(Employee employee);

    //分页查询
    List<Employee> intselectEmployeeLimit(EmployeePageQueryDTO employeePageQueryDTO);

    //查询总个数
    Integer intselectEmployeeCount();


    //根据主键id，更新员工信息
    @AutoFill(value = OperationType.UPDATE)
    void update(Employee employee);
    //根据主键id，查询员工
    Employee selectEmployeeById(Long id);
    //根据主键id，修改密码
    @AutoFill(value = OperationType.UPDATE)
    @Update("update employee set password = #{newPassword} where id = #{id}")
    void editPassword(Long id, String newPassword);

    //根据主键id 查密码
    @Select("select password from employee where id = #{id}")
    String selectPasswordById(Long id);

}
