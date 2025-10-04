package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordEditFailedException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;
@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;
    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */

    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();
        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // 对前端传过来的密码进行md5加密,再进行比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        log.info(password);
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }
    //添加员工
    @Override
    public void insertEmployee(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        //对象属性拷贝(前提是属性名必须一样)
        BeanUtils.copyProperties(employeeDTO,employee);

        //设置账号状态(1:正常，0：禁用),使用常量类
        employee.setStatus(StatusConstant.ENABLE);

        //设置密码,使用常量类，进行md5加密
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));

        /*//设置创建时间和修改时间
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());

        //设置当前记录的创建人和修改人
        employee.setCreateUser(BaseContext.getCurrentId());
        employee.setUpdateUser(BaseContext.getCurrentId());*/

        employeeMapper.insertEmployee(employee);
    }
    //编辑员工信息
    @Override
    public void updateEmployee(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        //对象属性拷贝(前提是属性名必须一样)
        BeanUtils.copyProperties(employeeDTO,employee);
        /*//修改时间
        employee.setUpdateTime(LocalDateTime.now());
        //设置当前记录修改人
        employee.setUpdateUser(BaseContext.getCurrentId());*/
        employeeMapper.update(employee);

    }
    //修改员工状态
    @Override
    public void updateStatus(Integer status, Long id) {
        Employee employee = Employee.builder()
                .status(status)
                .id(id)
                /*.updateTime(LocalDateTime.now())
                //设置当前记录修改人
                .updateUser(BaseContext.getCurrentId())*/
                .build();
        employeeMapper.update(employee);

    }

    //分页查询
    @Override
    public PageResult insertEmployeeLimit(EmployeePageQueryDTO employeePageQueryDTO) {
        //开始查询的索引
        Integer start = (employeePageQueryDTO.getPage() - 1) * employeePageQueryDTO.getPageSize();
        //将开始索引赋值给page
        employeePageQueryDTO.setPage(start);
        //总个数
        Integer count = employeeMapper.intselectEmployeeCount();
        List<Employee> list = employeeMapper.intselectEmployeeLimit(employeePageQueryDTO);
        return new PageResult(count, list);
    }
    //根据id查询员工
    @Override
    public Employee selectEmployeeById(Long id) {
        return employeeMapper.selectEmployeeById(id);
    }

    //修改密码
    @Override
    public void editPassword(PasswordEditDTO passwordEditDTO) {
        //得到要修改员工的id
        Long id = passwordEditDTO.getEmpId();
        //新密码和旧密码相同
        if(passwordEditDTO.getNewPassword().equals(passwordEditDTO.getOldPassword())){
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_EDIT_FAILED);
        }
        //原始密码和数据库里面的密码是否相同
        //前端传递过来的原始密码
        String oldPassword = passwordEditDTO.getOldPassword();
        //从数据库中查出原始密码
        String password = employeeMapper.selectPasswordById(id);
        //对旧密码进行加密判断是否与数据库中查出来的数据一样
        oldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        //原始密码和前端传递过来的原始密码不一样
        if(!password.equals(oldPassword)){
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_EDIT_FAILED);
        }
        //对新密码进行加密
        String newPassword = DigestUtils.md5DigestAsHex(passwordEditDTO.getNewPassword().getBytes());
        //根据主键id 将新密码给数据库
        employeeMapper.editPassword(id,newPassword);
    }
}
