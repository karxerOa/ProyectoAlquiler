package com.prueba.ProyectoAlquiler.controller;

import com.prueba.ProyectoAlquiler.dto.CategoriaDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.prueba.ProyectoAlquiler.model.Categoria;
import com.prueba.ProyectoAlquiler.service.interfaz.ICategoriaService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorías", description = "Clasificación de las prendas del catálogo.")
@RestController
@RequestMapping("/v1/categorias")
public class CategoriaController {

    private final ICategoriaService service;
    private final ModelMapper modelMapper;

    public CategoriaController(ICategoriaService service,
                               @Qualifier("categoriaMapper") ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar categorías")
    @GetMapping
    public ResponseEntity<List<CategoriaDto>> findAll() throws Exception {
        return ResponseEntity.ok(service.findAll().stream()
                .map(entity -> modelMapper.map(entity, CategoriaDto.class))
                .toList());
    }

    @Operation(summary = "Consultar una categoría por ID")
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDto> findById(@PathVariable Integer id) throws Exception {
        return ResponseEntity.ok(modelMapper.map(service.findById(id), CategoriaDto.class));
    }

    @Operation(summary = "Registrar una categoría")
    @ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
    @PostMapping
    public ResponseEntity<CategoriaDto> save(@RequestBody CategoriaDto categoria) throws Exception {
        categoria.setIdCategoria(null);
        Categoria entity = modelMapper.map(categoria, Categoria.class);
        Categoria obj = service.save(entity);
        return new ResponseEntity<>(modelMapper.map(obj, CategoriaDto.class), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar una categoría")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDto> update(@PathVariable Integer id, @RequestBody CategoriaDto categoria) throws Exception {
        categoria.setIdCategoria(id);
        Categoria entity = modelMapper.map(categoria, Categoria.class);
        Categoria obj = service.update(id, entity);
        return ResponseEntity.ok(modelMapper.map(obj, CategoriaDto.class));
    }

    @Operation(summary = "Eliminar una categoría")
    @ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
