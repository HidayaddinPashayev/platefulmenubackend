package com.Plateful.Plateful.modules.user.domain.port;

import com.Plateful.Plateful.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    User save(User user);

    void deleteByEmail(String email);

    List<User> findAll();
    
    // Legacy support - remove after migration
    @Deprecated
    Optional<User> findByUsername(String username);
    
    @Deprecated
    boolean existsByUsername(String username);
    
    @Deprecated
    void deleteByUsername(String username);
}
