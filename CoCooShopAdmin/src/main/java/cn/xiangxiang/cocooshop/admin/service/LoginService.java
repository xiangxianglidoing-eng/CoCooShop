package cn.xiangxiang.cocooshop.admin.service;

import cn.xiangxiang.cocooshop.admin.dto.request.LoginRequest;
import cn.xiangxiang.cocooshop.admin.dto.service.LoginDTO;

public interface LoginService {

    LoginDTO login(LoginRequest loginRequest);
}
