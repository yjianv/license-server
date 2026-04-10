package com.clovsoft.license.shiro;

import com.clovsoft.license.domain.Customer;
import com.clovsoft.license.domain.User;
import com.clovsoft.license.mapper.CustomerMapper;
import com.clovsoft.license.mapper.UserMapper;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.Set;

/**
 * Created by Jesse on 2014/10/27.
 */
public class LicenseServerShiroRealm extends AuthorizingRealm {
    @Autowired
    private UserMapper userMapper;

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = (String) principals.getPrimaryPrincipal();

        Set<String> roles = new HashSet<>();
        if ("admin".equalsIgnoreCase(username)) {
            roles.add("admin");
        } else {
            roles.add("customer");
        }

        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();
        authorizationInfo.setRoles(roles);

        return authorizationInfo;
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        UsernamePasswordToken token = (UsernamePasswordToken) authenticationToken;
        String username = token.getUsername().trim();
        String password = "";
        if (token.getPassword() != null) {
            password = new String(token.getPassword());
        }

        User user = userMapper.findByUserName(username);
        if (user != null) {
            if (user.getPassword().equalsIgnoreCase(password)) {
                SimpleAuthenticationInfo info = new SimpleAuthenticationInfo(username, password.toCharArray(), getName());
                return info;
            }
        }

        return null;
    }
}
