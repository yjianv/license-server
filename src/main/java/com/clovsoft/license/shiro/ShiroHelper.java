package com.clovsoft.license.shiro;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;

/**
 * Created by Jesse on 2015/6/6.
 */
public class ShiroHelper {

    public static boolean subjectHasRole(String roleName){
        Subject subject = SecurityUtils.getSubject();
        if (subject != null && subject.getPrincipal() != null) {
            return subject.hasRole(roleName);
        }
        return false;
    }

    public static boolean isLogin(){
        Subject subject = SecurityUtils.getSubject();
        if (subject != null && subject.getPrincipal() != null) {
           return true;
        }
        return false;
    }

}
