package com.otilm.provider.entity.keystore.service;

import com.otilm.api.exception.NotFoundException;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import java.util.List;

public interface LocationAttributeService {

    List<BaseAttribute> listLocationAttributes(EntityInstance entity);

    boolean validateLocationAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException;

    List<BaseAttribute> listPushCertificateAttributes(EntityInstance entity) throws NotFoundException;

    boolean validatePushCertificateAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException;

    List<BaseAttribute> listGenerateCsrAttributes(EntityInstance entity) throws NotFoundException;

    boolean validateGenerateCsrAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException;
}
