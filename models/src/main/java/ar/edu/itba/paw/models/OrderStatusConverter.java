package ar.edu.itba.paw.models;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConverter implements AttributeConverter<OrderStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(OrderStatus status) {
        if (status == null) {
            return null;
        }
        // Guardar el código del enum (1-6) en lugar del ordinal (0-5)
        return status.getCode();
    }

    @Override
    public OrderStatus convertToEntityAttribute(Integer code) {
        if (code == null) {
            return null;
        }
        // Leer el código de la BD y convertirlo al enum correspondiente
        return OrderStatus.getStatusByCode(code);
    }
}

