package com.otilm.provider.entity.keystore.dao;

import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntityInstanceRepository extends JpaRepository<EntityInstance, Long> {

    Optional<EntityInstance> findByName(String name);

    Optional<EntityInstance> findByUuid(String uuid);
}
