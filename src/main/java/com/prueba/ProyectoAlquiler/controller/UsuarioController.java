package com.prueba.ProyectoAlquiler.controller;

import com.prueba.ProyectoAlquiler.dto.UsuarioDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.prueba.ProyectoAlquiler.model.Usuario;
import com.prueba.ProyectoAlquiler.service.interfaz.IUsuarioService;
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

@Tag(name = "Usuarios", description = "Gestión de cuentas de acceso. Requiere el rol ADMIN.")
@RestController
@RequestMapping("/v1/usuarios")
public class UsuarioController {
    private final IUsuarioService service;
    private final ModelMapper modelMapper;

    public UsuarioController(IUsuarioService service,
        @Qualifier("usuarioMapper") ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar usuarios")
    @GetMapping
    public ResponseEntity<List<UsuarioDto>> findAll() throws Exception {
        return ResponseEntity.ok(service.findAll().stream().map(entity -> modelMapper.map(entity, UsuarioDto.class)).toList());
    }

    @Operation(summary = "Consultar un usuario por ID")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDto> findById(@PathVariable Integer id) throws Exception {
        return ResponseEntity.ok(modelMapper.map(service.findById(id), UsuarioDto.class));
    }

    @Operation(summary = "Registrar un usuario",
            description = "Indica el rol ADMIN mediante rolId. Las cuentas de empleado se crean desde el módulo Empleados.")
    @ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
    @PostMapping
    public ResponseEntity<UsuarioDto> save(@RequestBody UsuarioDto usuario) throws Exception {
        usuario.setIdUser(null);
        Usuario entity = modelMapper.map(usuario, Usuario.class);
        return new ResponseEntity<>(modelMapper.map(service.save(entity), UsuarioDto.class), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar un usuario",
            description = "Puedes actualizar cuentas de administrador. Omite password para conservar la contraseña actual.")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDto> update(@PathVariable Integer id, @RequestBody UsuarioDto usuario) throws Exception {
        usuario.setIdUser(id);
        Usuario entity = modelMapper.map(usuario, Usuario.class);
        return ResponseEntity.ok(modelMapper.map(service.update(id, entity), UsuarioDto.class));
    }

    @Operation(summary = "Eliminar un usuario")
    @ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) throws Exception {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
