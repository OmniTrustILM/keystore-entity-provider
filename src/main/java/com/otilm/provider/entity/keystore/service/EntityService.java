package com.otilm.provider.entity.keystore.service;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.model.connector.entity.EntityInstanceDto;
import com.otilm.api.model.connector.entity.EntityInstanceRequestDto;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import java.util.List;
import org.apache.sshd.client.session.ClientSession;

public interface EntityService {

    List<EntityInstanceDto> listEntityInstances();

    EntityInstance getEntityInstance(String entityUuid) throws NotFoundException;

    EntityInstanceDto createEntityInstance(EntityInstanceRequestDto request) throws AlreadyExistException;

    EntityInstanceDto updateEntityInstance(String entityUuid, EntityInstanceRequestDto request)
            throws NotFoundException;

    void removeEntityInstance(String entityUuid) throws NotFoundException;

    ClientSession getSession(String entityUuid) throws NotFoundException;
}
