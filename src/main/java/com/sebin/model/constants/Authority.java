package com.sebin.model.constants;

public enum Authority {

    // Spring 에서 지원하는 기능을 사용하기 위해서 predix로 ROLE + _ 사용 + 지정하고 싶은 권한명으로 명명
    // 아래가 아니더라도 ROLE_USER, ROLE_ADMIN 등도 가능함.
    ROLE_READ,
    ROLE_WRITE;


}
