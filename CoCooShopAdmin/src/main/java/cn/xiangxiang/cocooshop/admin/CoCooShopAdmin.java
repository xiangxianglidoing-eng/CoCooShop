package cn.xiangxiang.cocooshop.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.xiangxiang.cocooshop.admin", "cn.xiangxiang.cocooshop.base"})
public class CoCooShopAdmin {

    public static void main(String[] args) {
        SpringApplication.run(CoCooShopAdmin.class, args);
    }

}


