package com.guido.challenge.common.infrastructure.adapter.out.persistence.entities;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DeliveryStatusConverter implements AttributeConverter<DeliveryStatus, String> {

	@Override
	public String convertToDatabaseColumn(DeliveryStatus attribute) {
		return attribute == null ? null : attribute.getValue();
	}

	@Override
	public DeliveryStatus convertToEntityAttribute(String dbData) {
		return dbData == null ? null : DeliveryStatus.fromValue(dbData);
	}

}
