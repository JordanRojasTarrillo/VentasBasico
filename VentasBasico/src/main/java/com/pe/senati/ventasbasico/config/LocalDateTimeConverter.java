package com.pe.senati.ventasbasico.config;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Converter JSF para {@link LocalDateTime}.
 * Se usa en vistas para mostrar fecha/hora en formato: dd/MM/yyyy HH:mm.
 */
@FacesConverter(value = "localDateTimeConverter", managed = true)
public class LocalDateTimeConverter implements Converter<LocalDateTime> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public LocalDateTime getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        try {
            return LocalDateTime.parse(v, FMT);
        } catch (DateTimeParseException ex) {
            // fallback ISO (por si llega "2026-05-29T10:30:00")
            try {
                return LocalDateTime.parse(v);
            } catch (DateTimeParseException ex2) {
                throw new IllegalArgumentException("Fecha/hora inválida: " + v, ex2);
            }
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, LocalDateTime value) {
        if (value == null) return "";
        return FMT.format(value);
    }
}

