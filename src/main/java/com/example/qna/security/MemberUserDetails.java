package com.example.qna.security;

import com.example.qna.domain.Member;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// 시큐리티가 다루는 "로그인한 사람" 모양입니다.
// 우리 Member를 통째로 들고 있지 않고, 필요한 것만 복사해 둡니다.
@Getter
public class MemberUserDetails implements UserDetails {

    private final Long memberId;
    private final String email;
    private final String password;
    private final String role;

    public MemberUserDetails(Member member) {
        this.memberId = member.getId();
        this.email = member.getEmail();
        this.password = member.getPassword();
        this.role = member.getRole().name();
    }

    // 출입증(JWT)에 적힌 값으로 만듭니다. 출입증에는 이메일·비밀번호가 없으므로 비워 둡니다.
    public MemberUserDetails(Long memberId, String role) {
        this.memberId = memberId;
        this.email = null;
        this.password = null;
        this.role = role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 시큐리티는 역할 이름 앞에 ROLE_ 이 붙어 있기를 기대합니다.
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    // 시큐리티가 말하는 username은 "로그인 아이디"입니다. 여기서는 이메일입니다.
    @Override
    public String getUsername() {
        return email;
    }

    // 동시 접속 명단은 "로그인한 사람"을 열쇠로 세션을 셉니다.
    // 이 두 메서드가 없으면 로그인할 때마다 만들어지는 다른 객체를 다른 사람으로 세어,
    // 한 계정 한 자리 제한이 전혀 걸리지 않습니다. 같은 회원 번호면 같은 사람입니다.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof MemberUserDetails other && Objects.equals(memberId, other.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(memberId);
    }
}
