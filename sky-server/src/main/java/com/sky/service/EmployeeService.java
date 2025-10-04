package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

import java.util.List;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    //添加员工
    void insertEmployee(EmployeeDTO employeeDTO);
    //编辑员工
    void updateEmployee(EmployeeDTO employeeDTO);
    //修改员工状态
    void updateStatus(Integer status, Long id);

    //分页查询
    PageResult insertEmployeeLimit(EmployeePageQueryDTO employeePageQueryDTO);


    //根据id查询员工
    Employee selectEmployeeById(Long id);

    //修改密码
    void editPassword(PasswordEditDTO passwordEditDTO);
}
