package cn.xiangxiang.cocooshop.admin.service.impl;

import cn.xiangxiang.cocooshop.admin.dto.service.LoginDTO;
import cn.xiangxiang.cocooshop.admin.service.LoginService;
import cn.xiangxiang.cocooshop.admin.dto.request.LoginRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService {

    @Override
    public LoginDTO login(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(username);
        loginDTO.setToken("xxxxxxx");

        log.info("登录: userName: {}, token={}",loginDTO.getUsername(),loginDTO.getToken());
        log.error("登录: userName: {}, token={}",loginDTO.getUsername(),loginDTO.getToken());

        return loginDTO;
    }
}
