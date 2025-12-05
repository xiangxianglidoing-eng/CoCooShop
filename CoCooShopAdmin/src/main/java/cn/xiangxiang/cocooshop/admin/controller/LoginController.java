package cn.xiangxiang.cocooshop.admin.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.xiangxiang.cocooshop.common.http.BaseResponse;
import cn.xiangxiang.cocooshop.admin.dto.service.LoginDTO;
import cn.xiangxiang.cocooshop.admin.service.LoginService;
import cn.xiangxiang.cocooshop.admin.dto.request.LoginRequest;
import cn.xiangxiang.cocooshop.admin.vo.LoginResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/admin")
public class LoginController {

    @Resource
    private LoginService loginService;

    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@Validated @RequestBody LoginRequest loginRequest) {
        LoginDTO login = loginService.login(loginRequest);
        return BaseResponse.success(BeanUtil.copyProperties(login, LoginResponse.class));
    }
}
