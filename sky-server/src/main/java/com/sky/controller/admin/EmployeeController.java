package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Api("员工相关接口")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;
    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);
        Employee employee = employeeService.login(employeeLoginDTO);
        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();
        return Result.success(employeeLoginVO);
    }
    //添加员工
    @PostMapping
    public Result<String> insertEmployee(@RequestBody EmployeeDTO employeeDTO) {
        log.info("新增员工：{}", employeeDTO);
        employeeService.insertEmployee(employeeDTO);
        return Result.success();
    }

    //编辑员工信息
    @PutMapping
    public Result<String> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        log.info("要编辑的员工是{}", employeeDTO);
        employeeService.updateEmployee(employeeDTO);
        return Result.success();
    }
    //根据主键id，修改员工状态
    @PostMapping("/status/{status}")
    public Result<String> updateStatus(@PathVariable Integer status,Long id) {
        log.info("修改员工id为:{}",id);
        employeeService.updateStatus(status,id);
        return Result.success();
    }

    //根据主键id查询员工
    @GetMapping("/{id}")
    public Result<Employee> selectEmployeeById(@PathVariable Long id) {
        return Result.success(employeeService.selectEmployeeById(id));
    }
    //分页查询
    @GetMapping("/page")
    public Result<PageResult> insertEmployeeLimit(EmployeePageQueryDTO employeePageQueryDTO) {
        return Result.success(employeeService.insertEmployeeLimit(employeePageQueryDTO));
    }
    //修改密码
    //  未完善
    @PutMapping("/editPassword")
    public Result<String> editPassword(@RequestBody PasswordEditDTO passwordEditDTO) {
        employeeService.editPassword(passwordEditDTO);
        return Result.success();
    }
    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }
}
