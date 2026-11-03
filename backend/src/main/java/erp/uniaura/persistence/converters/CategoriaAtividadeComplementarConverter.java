package erp.uniaura.persistence.converters;

import cloudsupport.persistence.UnexpectedEnumValueException;

import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Optional;

@Converter(autoApply = true)
public class CategoriaAtividadeComplementarConverter implements AttributeConverter<CategoriaAtividadeComplementar, String> {

    // --- ENUM PARA O TEXTO GRAVADO NO BANCO ---
    @Override
    public String convertToDatabaseColumn(CategoriaAtividadeComplementar valor) {
        if (valor == null) {
            return null;
        }

        return valor.getId();
    }

    // --- TEXTO DO BANCO PARA O ENUM ---
    @Override
    public CategoriaAtividadeComplementar convertToEntityAttribute(String id) {
        if (id == null) {
            return null;
        }

        Optional<CategoriaAtividadeComplementar> encontrado = CategoriaAtividadeComplementar.getEnum(id);
        if (encontrado.isEmpty()) {
            throw new UnexpectedEnumValueException(id);
        }

        return encontrado.get();
    }
}
