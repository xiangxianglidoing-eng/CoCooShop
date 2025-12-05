package cn.xiangxiang.cocooshop.admin.service.impl;

import cn.xiangxiang.cocooshop.admin.config.JwtComponent;
import cn.xiangxiang.cocooshop.admin.domain.AdmUser;
import cn.xiangxiang.cocooshop.admin.dto.service.LoginDTO;
import cn.xiangxiang.cocooshop.admin.repository.AdmUserRepository;
import cn.xiangxiang.cocooshop.admin.service.LoginService;
import cn.xiangxiang.cocooshop.admin.dto.request.LoginRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService, UserDetailsService {
    @Resource
    private JwtComponent jwtComponent;

    @Resource
    private AdmUserRepository admUserRepository;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public LoginDTO login(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        String verifyCodes = loginRequest.getVerifyCodes();

        UserDetails userDetails = loadUserByUsername(username);
        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new BadCredentialsException("密码错误");
        }

        String token = jwtComponent.generateToken(userDetails);

        return LoginDTO.builder()
                .username(username)
                .token(token)
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<AdmUser> userOptional = admUserRepository.getByUsername(username);
        if (!userOptional.isPresent()) {
            log.warn("未查询到用户 username={}", username);
            throw new UsernameNotFoundException("未查询到用户");
        }

        return userOptional.get();
    }
}
