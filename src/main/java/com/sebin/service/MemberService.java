package com.sebin.service;

import com.sebin.entity.MemberEntity;
import com.sebin.exception.impl.AlreadyExistUserException;
import com.sebin.model.Auth;
import com.sebin.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
// Spring Security가 제공하는 서비스 사용하기 위해서 UserDetailsService 인터페이스 구현
public class MemberService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private final MemberRepository memberRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.memberRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("couldn't find user -> " + username));

    }

    // 로그인 등록하는 메소드
    public MemberEntity register(Auth.SignUp member){
        boolean exists = this.memberRepository.existsByUsername(member.getUsername());
        if(exists){
            throw new AlreadyExistUserException();
        }

        // pw가 원문 그대로 db에 저장되어 버리면 심각한 개인정보 보호 이슈가 있을 수 있음.
        // -> 암호화를 해서 db에 저장하게 됨
        member.setPassword(this.passwordEncoder.encode(member.getPassword()));

        var result = this.memberRepository.save(member.toEntity());

        return result;
    }

    // 로그인 검증하는 메소드
    public MemberEntity authenticate(Auth.SignIn member){

        // 아이디가 일치하지 않으면 Null을 가져올 테니까 -> memberRepository.findByUsername은 Optional 타입을 반환함.
        var user = this.memberRepository.findByUsername(member.getUsername())
                .orElseThrow(() -> new RuntimeException("존재하지 않는 ID 입니다."));

        // 비밀번호가 일치하지 않는다면
        if(!this.passwordEncoder.matches(member.getPassword(), user.getPassword())){
            throw new RuntimeException("비밀번호가 일치 하지 않습니다");
        }

        return user;
    }

    //
}
