package cn.xiangxiang.cocooshop.admin.repository;

import cn.xiangxiang.cocooshop.admin.domain.AdmUser;
import cn.xiangxiang.cocooshop.admin.mapper.AdmUserMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Repository
public class AdmUserRepository {

    @Resource
    private AdmUserMapper admUserMapper;

    public Optional<AdmUser> getByUsername(String username) {
        List<AdmUser> admUsers = admUserMapper.selectList(Wrappers.lambdaQuery(AdmUser.class).eq(AdmUser::getUsername, username));
        return admUsers.isEmpty() ? Optional.empty() : Optional.of(admUsers.get(0));
    }
}
