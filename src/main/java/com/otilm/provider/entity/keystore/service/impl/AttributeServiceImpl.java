package com.otilm.provider.entity.keystore.service.impl;

import com.otilm.api.exception.ValidationError;
import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.AttributeType;
import com.otilm.api.model.common.attribute.common.AttributeVersion;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallback;
import com.otilm.api.model.common.attribute.common.callback.AttributeCallbackMapping;
import com.otilm.api.model.common.attribute.common.callback.AttributeValueTarget;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.common.properties.DataAttributeProperties;
import com.otilm.api.model.common.attribute.v2.DataAttributeV2;
import com.otilm.api.model.common.attribute.v2.content.BaseAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.StringAttributeContentV2;
import com.otilm.api.model.core.credential.CredentialDto;
import com.otilm.core.util.AttributeDefinitionUtils;
import com.otilm.provider.entity.keystore.AttributeConstants;
import com.otilm.provider.entity.keystore.enums.AuthenticationType;
import com.otilm.provider.entity.keystore.service.AttributeService;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class AttributeServiceImpl implements AttributeService {
    private static final Logger logger = LoggerFactory.getLogger(AttributeServiceImpl.class);

    @Override
    public List<BaseAttribute> getAttributes(String kind) {

        logger.info("Getting the Attributes for {}", kind);

        if (isKindSupported(kind)) {
            List<BaseAttribute> attrs = new ArrayList<>();

            DataAttributeV2 host = new DataAttributeV2();
            host.setUuid("5e9146a6-da8a-403f-99cb-d5d64d93ce1c");
            host.setName(AttributeConstants.ATTRIBUTE_HOST);
            host.setDescription("Hostname or IP address of the target system");
            host.setType(AttributeType.DATA);
            host.setContentType(AttributeContentType.STRING);
            DataAttributeProperties hostProperties = new DataAttributeProperties();
            hostProperties.setLabel(AttributeConstants.ATTRIBUTE_HOST_LABEL);
            hostProperties.setRequired(true);
            hostProperties.setReadOnly(false);
            hostProperties.setVisible(true);
            hostProperties.setList(false);
            hostProperties.setMultiSelect(false);
            host.setProperties(hostProperties);
            attrs.add(host);

            List<BaseAttributeContentV2<?>> authTypes = new ArrayList<>();
            for (AuthenticationType authType : AuthenticationType.values()) {
                StringAttributeContentV2 auth = new StringAttributeContentV2(authType.getCode());
                authTypes.add(auth);
            }

            DataAttributeV2 authType = new DataAttributeV2();
            authType.setUuid("c6d5a3ef-bed6-49c6-ae51-2768026a8052");
            authType.setName(AttributeConstants.ATTRIBUTE_AUTH_TYPE);
            authType.setDescription("Authentication type to create the Entity instance");
            authType.setType(AttributeType.DATA);
            authType.setContentType(AttributeContentType.STRING);
            DataAttributeProperties authTypeProperties = new DataAttributeProperties();
            authTypeProperties.setLabel(AttributeConstants.ATTRIBUTE_AUTH_TYPE_LABEL);
            authTypeProperties.setRequired(true);
            authTypeProperties.setReadOnly(false);
            authTypeProperties.setVisible(true);
            authTypeProperties.setList(true);
            authTypeProperties.setMultiSelect(false);
            authType.setProperties(authTypeProperties);
            authType.setContent(authTypes);
            attrs.add(authType);

            DataAttributeV2 credential = new DataAttributeV2();
            credential.setUuid("931073c0-0765-4e6d-904e-8b6364bb66ec");
            credential.setName(AttributeConstants.ATTRIBUTE_CREDENTIAL);
            credential.setDescription("Credential to authenticate to target server");
            credential.setType(AttributeType.DATA);
            credential.setContentType(AttributeContentType.CREDENTIAL);
            DataAttributeProperties credentialProperties = new DataAttributeProperties();
            credentialProperties.setLabel(AttributeConstants.ATTRIBUTE_CREDENTIAL_LABEL);
            credentialProperties.setRequired(true);
            credentialProperties.setReadOnly(false);
            credentialProperties.setVisible(true);
            credentialProperties.setList(true);
            credentialProperties.setMultiSelect(false);
            credential.setProperties(credentialProperties);

            Set<AttributeCallbackMapping> mappings = new HashSet<>();
            mappings
                    .add(new AttributeCallbackMapping(AttributeConstants.ATTRIBUTE_AUTH_TYPE, "credentialKind",
                            AttributeValueTarget.PATH_VARIABLE));

            AttributeCallback listCredentialCallback = new AttributeCallback();
            listCredentialCallback.setCallbackContext("core/getCredentials");
            listCredentialCallback.setCallbackMethod("GET");
            listCredentialCallback.setMappings(mappings);
            credential.setAttributeCallback(listCredentialCallback);

            attrs.add(credential);

            return attrs;
        } else {
            throw new IllegalStateException("Unsupported kind " + kind);
        }
    }

    @Override
    public boolean validateAttributes(String kind, List<RequestAttribute> attributes) {
        if (attributes == null) {
            return false;
        }

        for (RequestAttribute attribute : attributes) {
            if (attribute.getVersion() != AttributeVersion.V2) {
                throw new ValidationException(ValidationError
                        .create("Attribute {} has an unsupported version, only v2 is supported.", attribute.getName()));
            }
        }

        AttributeDefinitionUtils.validateAttributes(getAttributes(kind), attributes);

        return true;
    }

    private boolean isKindSupported(String kind) {
        return kind.equals("Keystore");
    }

    private boolean isCredentialSupported(CredentialDto credential) {
        if (StringUtils.isNotBlank(credential.getKind())) {
            if (credential.getKind().equals("Basic")) {
                return true;
            }
        }

        for (AuthenticationType c : AuthenticationType.values()) {
            if (c.name().equals(credential.getKind())) {
                return true;
            }
        }
        return false;
    }

}
