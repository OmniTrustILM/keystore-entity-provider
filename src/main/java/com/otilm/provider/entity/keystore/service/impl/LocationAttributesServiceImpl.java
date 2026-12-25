package com.otilm.provider.entity.keystore.service.impl;

import com.otilm.api.exception.ValidationException;
import com.otilm.api.model.client.attribute.RequestAttribute;
import com.otilm.api.model.common.attribute.common.AttributeType;
import com.otilm.api.model.common.attribute.common.BaseAttribute;
import com.otilm.api.model.common.attribute.common.constraint.RegexpAttributeConstraint;
import com.otilm.api.model.common.attribute.common.content.AttributeContentType;
import com.otilm.api.model.common.attribute.common.properties.DataAttributeProperties;
import com.otilm.api.model.common.attribute.v2.DataAttributeV2;
import com.otilm.api.model.common.attribute.v2.content.BaseAttributeContentV2;
import com.otilm.api.model.common.attribute.v2.content.StringAttributeContentV2;
import com.otilm.core.util.AttributeDefinitionUtils;
import com.otilm.provider.entity.keystore.AttributeConstants;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import com.otilm.provider.entity.keystore.enums.KeystoreType;
import com.otilm.provider.entity.keystore.service.LocationAttributeService;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LocationAttributesServiceImpl implements LocationAttributeService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<BaseAttribute> listLocationAttributes(EntityInstance entity) {
        logger
                .info("Getting the Attributes for Location of Entity {} with UUID {}", entity.getName(),
                        entity.getUuid());

        List<BaseAttribute> attrs = new ArrayList<>();
        attrs.add(buildKeystorePathAttribute());
        attrs.add(buildKeystorePasswordAttribute());
        attrs.add(buildKeystoreTypeAttribute());

        return attrs;
    }

    @Override
    public boolean validateLocationAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException {
        AttributeDefinitionUtils.validateAttributes(listLocationAttributes(entity), attributes);

        String keystoreType = AttributeDefinitionUtils
                .getSingleItemAttributeContentValue(AttributeConstants.ATTRIBUTE_KEYSTORE_TYPE, attributes,
                        StringAttributeContentV2.class)
                .getData();

        if (!isKeystoreTypeSupported(keystoreType)) {
            logger.debug("Unsupported Keystore type {}", keystoreType);
            throw new ValidationException("Unsupported Keystore type " + keystoreType);
        }

        return true;
    }

    @Override
    public List<BaseAttribute> listPushCertificateAttributes(EntityInstance entity) {
        logger.info("Getting the Attributes for Push of Entity {} with UUID {}", entity.getName(), entity.getUuid());

        List<BaseAttribute> attrs = new ArrayList<>();
        attrs.add(buildAliasAttribute());

        return attrs;
    }

    @Override
    public boolean validatePushCertificateAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException {
        AttributeDefinitionUtils.validateAttributes(listPushCertificateAttributes(entity), attributes);
        return true;
    }

    @Override
    public List<BaseAttribute> listGenerateCsrAttributes(EntityInstance entity) {
        logger
                .info("Getting the Attributes to generate CSR of Entity {} with UUID {}", entity.getName(),
                        entity.getUuid());

        List<BaseAttribute> attrs = new ArrayList<>();
        attrs.add(buildAliasAttribute());
        attrs.add(buildKeyAlgorithmAttribute());
        attrs.add(buildKeySizeAttribute());
        attrs.add(buildDnAttribute());
        attrs.add(buildSignatureAlgorithmAttribute());

        return attrs;
    }

    @Override
    public boolean validateGenerateCsrAttributes(EntityInstance entity, List<RequestAttribute> attributes)
            throws ValidationException {
        AttributeDefinitionUtils.validateAttributes(listGenerateCsrAttributes(entity), attributes);
        return true;
    }

    private boolean isKeystoreTypeSupported(String keystoreType) {
        for (KeystoreType c : KeystoreType.values()) {
            if (c.name().equals(keystoreType)) {
                return true;
            }
        }
        return false;
    }

    private DataAttributeV2 buildKeystorePathAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("12f55fa9-49a3-4afe-906b-ad48c76641ce");
        attribute.setName(AttributeConstants.ATTRIBUTE_KEYSTORE_PATH);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_KEYSTORE_PATH_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("Full path to the Keystore located on the Entity");
        attribute
                .setConstraints(List
                        .of(new RegexpAttributeConstraint("Keystore Location in the entity", "Enter the valid path",
                                "^(/[^/ ]*)+/?$")));
        return attribute;
    }

    private DataAttributeV2 buildKeystorePasswordAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("12ad2fd2-6ca1-4770-a28d-c2eb35ed02da");
        attribute.setName(AttributeConstants.ATTRIBUTE_KEYSTORE_PASSWORD);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.SECRET);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_KEYSTORE_PASSWORD_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("Password for the Keystore");
        return attribute;
    }

    private DataAttributeV2 buildKeystoreTypeAttribute() {
        List<BaseAttributeContentV2<?>> keystoreTypes = new ArrayList<>();
        for (KeystoreType keystoreType : KeystoreType.values()) {
            StringAttributeContentV2 ks = new StringAttributeContentV2(keystoreType.getCode());
            keystoreTypes.add(ks);
        }

        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("731d8858-7c9c-4f84-8d87-937d81d3447b");
        attribute.setName(AttributeConstants.ATTRIBUTE_KEYSTORE_TYPE);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_KEYSTORE_TYPE_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(true);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setContent(keystoreTypes);
        attribute.setDescription("Type of the Keystore");
        return attribute;
    }

    private DataAttributeV2 buildAliasAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("a89139d5-d0de-443a-ad54-9b98a592ab6c");
        attribute.setName(AttributeConstants.ATTRIBUTE_ALIAS_NAME);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_ALIAS_NAME_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setContent(List.of(new StringAttributeContentV2("ilm")));
        attribute.setDescription("Alias name");
        return attribute;
    }

    private DataAttributeV2 buildKeyAlgorithmAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("d76ae29c-45a8-4b01-a387-0285303db52e");
        attribute.setName(AttributeConstants.ATTRIBUTE_KEY_ALG_NAME);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_KEY_ALG_NAME_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("Sets the key algorithm");
        return attribute;
    }

    private DataAttributeV2 buildKeySizeAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("d98331cb-5af2-4a0a-b254-c694e9d3e130");
        attribute.setName(AttributeConstants.ATTRIBUTE_KEY_SIZE_NAME);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_KEY_SIZE_NAME_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("Sets the key size for the given algorithm");
        return attribute;
    }

    private DataAttributeV2 buildDnAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("63b7bb4e-751d-4546-bf77-2eb8217e1207");
        attribute.setName(AttributeConstants.ATTRIBUTE_DN_NAME);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_DN_NAME_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("DN for the certificate signing request");
        return attribute;
    }

    private DataAttributeV2 buildSignatureAlgorithmAttribute() {
        DataAttributeV2 attribute = new DataAttributeV2();
        attribute.setUuid("724c38bb-2d12-4986-a690-781d0382fe1f");
        attribute.setName(AttributeConstants.ATTRIBUTE_SIG_ALG_NAME);
        attribute.setType(AttributeType.DATA);
        attribute.setContentType(AttributeContentType.STRING);
        DataAttributeProperties properties = new DataAttributeProperties();
        properties.setLabel(AttributeConstants.ATTRIBUTE_SIG_ALG_NAME_LABEL);
        properties.setRequired(true);
        properties.setReadOnly(false);
        properties.setVisible(true);
        properties.setList(false);
        properties.setMultiSelect(false);
        attribute.setProperties(properties);
        attribute.setDescription("Signature algorithm to sign the certificate signing request");
        return attribute;
    }
}
