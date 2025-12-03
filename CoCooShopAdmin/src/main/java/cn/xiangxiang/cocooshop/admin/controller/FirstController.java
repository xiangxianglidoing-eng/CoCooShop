package cn.xiangxiang.cocooshop.admin.controller;

import cn.xiangxiang.cocooshop.base.common.http.BaseResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
public class FirstController {

    @GetMapping("/helloWorld")
    public BaseResponse<Date> helloWorld(){
        return BaseResponse.success(new Date());
    }

}
