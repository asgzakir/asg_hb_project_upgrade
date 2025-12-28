package com.asg.hb.common.util;

import com.asg.hb.common.enums.PeriodNumber;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PeriodNumberConverter implements AttributeConverter<PeriodNumber, Integer> {

    @Override
    public Integer convertToDatabaseColumn(PeriodNumber periodNumber) {
        if (periodNumber == null) {
            return null;
        }
        return periodNumber.getNumber();
    }

    @Override
    public PeriodNumber convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return PeriodNumber.of(dbData);
    }
}