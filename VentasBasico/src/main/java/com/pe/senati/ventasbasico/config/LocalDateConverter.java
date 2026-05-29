package com.pe.senati.ventasbasico.config;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Converter JSF para {@link LocalDate}.
 * Útil para inputs HTML type="date" (formato esperado: yyyy-MM-dd).
 */
@FacesConverter(value = "localDateConverter", managed = true)
public class LocalDateConverter implements Converter<LocalDate> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    @Override
    public LocalDate getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        try {
            return LocalDate.parse(v, FMT);
        } catch (DateTimeParseException ex) {
            // Dejar que JSF muestre error de conversión estándar
            throw new IllegalArgumentException("Fecha inválida: " + v, ex);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, LocalDate value) {
        if (value == null) return "";
        return FMT.format(value);
    }
}

