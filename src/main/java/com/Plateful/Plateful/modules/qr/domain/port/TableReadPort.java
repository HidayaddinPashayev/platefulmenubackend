package com.Plateful.Plateful.modules.qr.domain.port;

import com.Plateful.Plateful.entity.TableEntity;

import java.util.Optional;

public interface TableReadPort {
    Optional<TableEntity> findById(Long id);
}
