package com.loanmanagement.auth.service;

import com.loanmanagement.auth.entity.User;
import com.loanmanagement.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshSessionService {
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public int revokeAllActiveForUser(User user) {
        return refreshTokenRepository.revokeAllActiveForUser(user);
    }
}
