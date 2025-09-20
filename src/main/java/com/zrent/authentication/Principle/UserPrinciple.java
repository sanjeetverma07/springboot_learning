package com.zrent.authentication.Principle;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.zrent.authentication.Model.User;

public class UserPrinciple implements UserDetails {
    private User user;

    public UserPrinciple(User user) {
        this.user = user;
    }

    @Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    String role = user.getRoles();
    if (role == null || role.isBlank()) {
        role = "USER";
    }
    return List.of(new SimpleGrantedAuthority(role));
}

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
