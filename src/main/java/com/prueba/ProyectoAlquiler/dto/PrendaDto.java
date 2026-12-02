package com.prueba.ProyectoAlquiler.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrendaDto {
    private Integer idPrenda;
    private String nombre;
    private String descripcion;
    private String talla;
    private String color;
    private BigDecimal precioAlquiler;
    private String estado;
    @Schema(description = "URL de datos Base64 JPG o PNG de hasta 1 MiB y 16 megapíxeles. "
            + "Solo ADMIN puede enviar este campo.")
    private String imagen;

    private String categoriaNombre;
    private Integer categoriaId;
}
