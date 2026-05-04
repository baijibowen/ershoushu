package com.campus.booktrade.config;

import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String studentId) throws UsernameNotFoundException {
        com.campus.booktrade.dto.UserDTO user = userService.getUserByStudentId(studentId);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + studentId);
        }
        return new org.springframework.security.core.userdetails.User(
                user.getStudentId(),
                "",
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))
        );
    }
}
