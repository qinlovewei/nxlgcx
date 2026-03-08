package com.nxlgcx.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.nxlgcx.system.entity.SysUser;
import com.nxlgcx.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevUserPasswordInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        List<String> testUsers = List.of("admin", "teacher1", "student1");

        for (String username : testUsers) {
            SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, username)
                    .last("limit 1"));

            if (user == null) {
                continue;
            }

            if (!passwordEncoder.matches("123456", user.getPasswordHash())) {
                String newHash = passwordEncoder.encode("123456");
                sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, user.getId())
                        .set(SysUser::getPasswordHash, newHash));
                log.info("[DEV] reset password to 123456 for user: {}", username);
            }
        }
    }
}
