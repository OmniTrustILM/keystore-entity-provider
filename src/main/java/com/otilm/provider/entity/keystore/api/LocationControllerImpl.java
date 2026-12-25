package com.otilm.provider.entity.keystore.api;

import com.otilm.api.exception.LocationException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.interfaces.connector.entity.LocationController;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.connector.entity.GenerateCsrRequestDto;
import com.otilm.api.model.connector.entity.GenerateCsrResponseDto;
import com.otilm.api.model.connector.entity.LocationDetailRequestDto;
import com.otilm.api.model.connector.entity.LocationDetailResponseDto;
import com.otilm.api.model.connector.entity.PushCertificateRequestDto;
import com.otilm.api.model.connector.entity.PushCertificateResponseDto;
import com.otilm.api.model.connector.entity.RemoveCertificateRequestDto;
import com.otilm.api.model.connector.entity.RemoveCertificateResponseDto;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import com.otilm.provider.entity.keystore.service.EntityService;
import com.otilm.provider.entity.keystore.service.LocationAttributeService;
import com.otilm.provider.entity.keystore.service.LocationService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocationControllerImpl implements LocationController {

    LocationService locationService;
    EntityService entityService;
    LocationAttributeService locationAttributeService;

    @Autowired
    public void setLocationService(LocationService locationService) {
        this.locationService = locationService;
    }

    @Autowired
    public void setEntityService(EntityService entityService) {
        this.entityService = entityService;
    }

    @Autowired
    public void setLocationAttributeService(LocationAttributeService locationAttributeService) {
        this.locationAttributeService = locationAttributeService;
    }

    @Override
    public LocationDetailResponseDto getLocationDetail(String entityUuid, LocationDetailRequestDto request)
            throws NotFoundException, LocationException {
        return locationService.getLocationDetail(entityUuid, request);
    }

    @Override
    public PushCertificateResponseDto pushCertificateToLocation(String entityUuid, PushCertificateRequestDto request)
            throws NotFoundException, LocationException {
        return locationService.pushCertificateToLocation(entityUuid, request);
    }

    @Override
    public List<BaseAttribute> listPushCertificateAttributes(String entityUuid) throws NotFoundException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        return locationAttributeService.listPushCertificateAttributes(entity);
    }

    @Override
    public void validatePushCertificateAttributes(String entityUuid, List<RequestAttribute> pushAttributes)
            throws NotFoundException, ValidationException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        locationAttributeService.validatePushCertificateAttributes(entity, pushAttributes);
    }

    @Override
    public RemoveCertificateResponseDto removeCertificateFromLocation(String entityUuid,
            RemoveCertificateRequestDto request) throws NotFoundException, LocationException {
        return locationService.removeCertificateFromLocation(entityUuid, request);
    }

    @Override
    public GenerateCsrResponseDto generateCsrLocation(String entityUuid, GenerateCsrRequestDto request)
            throws NotFoundException, LocationException {
        return locationService.generateCsrLocation(entityUuid, request);
    }

    @Override
    public List<BaseAttribute> listGenerateCsrAttributes(String entityUuid) throws NotFoundException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        return locationAttributeService.listGenerateCsrAttributes(entity);
    }

    @Override
    public void validateGenerateCsrAttributes(String entityUuid, List<RequestAttribute> csrAttributes)
            throws NotFoundException, ValidationException {
        EntityInstance entity = entityService.getEntityInstance(entityUuid);
        locationAttributeService.validateGenerateCsrAttributes(entity, csrAttributes);
    }
}
