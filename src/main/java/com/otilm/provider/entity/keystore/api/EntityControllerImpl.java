package com.otilm.provider.entity.keystore.api;

import com.otilm.api.exception.AlreadyExistException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.interfaces.connector.entity.EntityController;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.connector.entity.EntityInstanceDto;
import com.otilm.api.model.connector.entity.EntityInstanceRequestDto;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import com.otilm.provider.entity.keystore.service.EntityService;
import com.otilm.provider.entity.keystore.service.LocationAttributeService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EntityControllerImpl implements EntityController {

    EntityService entityService;
    LocationAttributeService locationAttributeService;

    @Autowired
    public void setEntityService(EntityService entityService) {
        this.entityService = entityService;
    }

    @Autowired
    public void setLocationAttributeService(LocationAttributeService locationAttributeService) {
        this.locationAttributeService = locationAttributeService;
    }

    @Override
    public List<EntityInstanceDto> listEntityInstances() {
        return entityService.listEntityInstances();
    }

    @Override
    public EntityInstanceDto getEntityInstance(String entityUuid) throws NotFoundException {
        return entityService.getEntityInstance(entityUuid).mapToDto();
    }

    @Override
    public EntityInstanceDto createEntityInstance(EntityInstanceRequestDto request) throws AlreadyExistException {
        return entityService.createEntityInstance(request);
    }

    @Override
    public EntityInstanceDto updateEntityInstance(String entityUuid, EntityInstanceRequestDto request)
            throws NotFoundException {
        return entityService.updateEntityInstance(entityUuid, request);
    }

    @Override
    public void removeEntityInstance(String entityUuid) throws NotFoundException {
        entityService.removeEntityInstance(entityUuid);
    }

    @Override
    public List<BaseAttribute> listLocationAttributes(String entityUuid) throws NotFoundException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        return locationAttributeService.listLocationAttributes(entity);
    }

    @Override
    public void validateLocationAttributes(String entityUuid, List<RequestAttribute> attributes)
            throws ValidationException, NotFoundException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        locationAttributeService.validateLocationAttributes(entity, attributes);
    }
}
