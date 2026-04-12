package com.epam.rd.autocode.assessment.appliances.config;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    private final Long clientId;
    private final Long employeeId;

    public CustomUserDetails(Long id,
                             String username,
                             String password,
                             Collection<? extends GrantedAuthority> authorities,
                             Long clientId,
                             Long employeeId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
        this.clientId = clientId;
        this.employeeId = employeeId;
    }

    public Long getClientId() { return clientId; }
    public Long getEmployeeId() { return employeeId; }

    public boolean isClient() { return clientId != null; }
    public boolean isEmployee() { return employeeId != null; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
