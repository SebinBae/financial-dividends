package com.sebin.model;

import com.sebin.entity.MemberEntity;
import lombok.Data;

import java.util.List;

public class Auth {

    // Signin은 서비스에 접속
    @Data
    public static class SignIn{
        private String username;
        private String password;
    }

    // Signup은 회원가입
    @Data
    public static class SignUp{
        private String username;
        private String password;
        private List<String> roles;

        public MemberEntity toEntity(){
            return MemberEntity.builder()
                    .username(this.username)
                    .password(this.password)
                    .roles(this.roles)
                    .build();
        }
    }



}
