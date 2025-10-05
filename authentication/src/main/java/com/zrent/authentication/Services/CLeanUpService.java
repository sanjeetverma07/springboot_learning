package com.zrent.authentication.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zrent.authentication.Model.TokenDB;
import com.zrent.authentication.repository.TokenDBRepository;
import com.zrent.authentication.repository.UserDetailsRepository;
import com.zrent.authentication.repository.UserRepository;

@Service
public class CLeanUpService {

    private final TokenDBRepository tokenDBRepository;
    private final UserRepository userRepository;
    private final UserDetailsRepository userDetailsRepository;

    public CLeanUpService(TokenDBRepository tokenDBRepository, UserRepository userRepository, UserDetailsRepository userDetailsRepository) {
        this.tokenDBRepository = tokenDBRepository;
        this.userRepository = userRepository;
        this.userDetailsRepository = userDetailsRepository;
    }

    // Run every day at 2:00 AM
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void deleteExpiredTokens() {
        String now = String.valueOf(System.currentTimeMillis());

        // Get all expired or used tokens
        List<TokenDB> tokens = tokenDBRepository.findByIsUsedTrueOrExpiresAtLessThan(now);

    for (TokenDB token : tokens) {
        String userId = token.getUserId();
        
        userRepository.findById(userId).ifPresent(user -> {
            if (!user.isVerified()) {
                // Delete UserDetails
                userDetailsRepository.findByUserId(userId).ifPresent(userDetails -> userDetailsRepository.delete(userDetails));
                // Delete User
                userRepository.delete(user);
            }
            // Delete Token in all cases
            tokenDBRepository.delete(token);
            System.out.println("Deleted userId: " + userId + " and associated token");
        });
    }

        System.out.println("Cleanup completed at " + LocalDateTime.now());
    }
}
