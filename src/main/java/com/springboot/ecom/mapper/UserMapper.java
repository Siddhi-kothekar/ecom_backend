package com.springboot.ecom.mapper;

import com.springboot.ecom.enums.Role;
import com.springboot.ecom.model.User;

public class UserMapper {
    public static User convertDtoToEntity(String username,String password,Role role){

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);

        return user;
    }
}
