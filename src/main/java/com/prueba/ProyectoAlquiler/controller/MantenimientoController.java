package com.prueba.ProyectoAlquiler.controller;

import com.prueba.ProyectoAlquiler.dto.MantenimientoDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.prueba.ProyectoAlquiler.model.Mantenimiento;
import com.prueba.ProyectoAlquiler.service.interfaz.IMantenimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Mantenimientos", description = "Seguimiento del mantenimiento de las prendas.")
@RestController
@RequestMapping("/v1/mantenimientos")
public class MantenimientoController {
    private final IMantenimientoService service;
    private final ModelMapper modelMapper;

    public MantenimientoController(IMantenimientoService service,
        @Qualifier("mantenimientoMapper") ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar mantenimientos")
    @GetMapping
    public ResponseEntity<List<MantenimientoDto>> findAll() throws Exception {
        return ResponseEntity.ok(service.findAll().stream().map(entity -> modelMapper.map(entity, MantenimientoDto.class)).toList());
    }

    @Operation(summary = "Consultar un mantenimiento por ID")
    @GetMapping("/{id}")
    public ResponseEntity<MantenimientoDto> findById(@PathVariable Integer id) throws Exception {
        return ResponseEntity.ok(modelMapper.map(service.findById(id), MantenimientoDto.class));
    }

    @Operation(summary = "Registrar un mantenimiento")
    @ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
    @PostMapping
    public ResponseEntity<MantenimientoDto> save(@RequestBody MantenimientoDto mantenimiento) throws Exception {
        mantenimiento.setIdMantenimiento(null);
        Mantenimiento entity = modelMapper.map(mantenimiento, Mantenimiento.class);
        return new ResponseEntity<>(modelMapper.map(service.save(entity), MantenimientoDto.class), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar un mantenimiento")
    @PutMapping("/{id}")
    public ResponseEntity<MantenimientoDto> update(@PathVariable Integer id, @RequestBody MantenimientoDto mantenimiento) throws Exception {
        mantenimiento.setIdMantenimiento(id);
        Mantenimiento entity = modelMapper.map(mantenimiento, Mantenimiento.class);
        return ResponseEntity.ok(modelMapper.map(service.update(id, entity), MantenimientoDto.class));
    }

    @Operation(summary = "Eliminar un mantenimiento")
    @ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
