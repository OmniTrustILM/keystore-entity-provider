package com.otilm.provider.entity.keystore.service;

import com.otilm.api.exception.LocationException;
import com.otilm.api.exception.NotFoundException;
import com.otilm.api.model.connector.entity.GenerateCsrRequestDto;
import com.otilm.api.model.connector.entity.GenerateCsrResponseDto;
import com.otilm.api.model.connector.entity.LocationDetailRequestDto;
import com.otilm.api.model.connector.entity.LocationDetailResponseDto;
import com.otilm.api.model.connector.entity.PushCertificateRequestDto;
import com.otilm.api.model.connector.entity.PushCertificateResponseDto;
import com.otilm.api.model.connector.entity.RemoveCertificateRequestDto;
import com.otilm.api.model.connector.entity.RemoveCertificateResponseDto;

public interface LocationService {

    LocationDetailResponseDto getLocationDetail(String entityUuid, LocationDetailRequestDto request)
            throws NotFoundException, LocationException;

    PushCertificateResponseDto pushCertificateToLocation(String entityUuid, PushCertificateRequestDto request)
            throws NotFoundException, LocationException;

    RemoveCertificateResponseDto removeCertificateFromLocation(String entityUuid, RemoveCertificateRequestDto request)
            throws NotFoundException, LocationException;

    GenerateCsrResponseDto generateCsrLocation(String entityUuid, GenerateCsrRequestDto request)
            throws NotFoundException, LocationException;
}
