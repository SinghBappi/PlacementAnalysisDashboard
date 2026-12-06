package com.nlogistic.dao;

import com.nlogistic.model.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenDAO {
    Optional<PasswordResetToken> findValidToken(String token);
    Long createToken(PasswordResetToken token);
    boolean markUsed(Long tokenId);
    int deleteExpiredTokens();
}
