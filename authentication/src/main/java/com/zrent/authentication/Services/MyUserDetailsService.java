package com.zrent.authentication.Services;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Principle.UserPrinciple;
import com.zrent.authentication.repository.UserRepository;

@Service
public class MyUserDetailsService  implements UserDetailsService{
    @Autowired
    private UserRepository repo;

    @Override
    public UserDetails loadUserByUsername (String username) throws UsernameNotFoundException {
        User user =  repo.findByEmail(username);
        if(user==null){
            throw new CustomError("User Not Found", 404);
        }
        return new UserPrinciple(user);
    }
}
