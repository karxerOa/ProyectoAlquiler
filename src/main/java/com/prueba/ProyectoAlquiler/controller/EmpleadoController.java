package com.prueba.ProyectoAlquiler.controller;

import com.prueba.ProyectoAlquiler.dto.EmpleadoDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.prueba.ProyectoAlquiler.model.Empleado;
import com.prueba.ProyectoAlquiler.service.interfaz.IEmpleadoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Empleados", description = "Fichas del personal y cuentas de empleado asociadas.")
@RestController
@RequestMapping("/v1/empleados")
public class EmpleadoController {

    private final IEmpleadoService service;
    private final ModelMapper modelMapper;

    public EmpleadoController(IEmpleadoService service,
        @Qualifier("empleadoMapper") ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    @Operation(summary = "Listar empleados")
    @GetMapping // 200 -> ok
    public ResponseEntity<List<EmpleadoDto>> findAll() throws Exception{
        return ResponseEntity.ok(service.findAll().stream().map(entity -> modelMapper.map(entity, EmpleadoDto.class)).toList());
    }

    @Operation(summary = "Consultar un empleado por ID")
    @GetMapping("/{id}") // 200 -> ok
    public ResponseEntity<EmpleadoDto> findById(@PathVariable Integer id) throws Exception{
        return ResponseEntity.ok(modelMapper.map(service.findById(id), EmpleadoDto.class));
    }

    @Operation(summary = "Consultar mi ficha de empleado",
            description = "Devuelve la ficha de empleado vinculada a la cuenta del JWT.")
    @GetMapping("/me")
    public ResponseEntity<EmpleadoDto> findCurrentEmployee(Authentication authentication) throws Exception {
        return ResponseEntity.ok(modelMapper.map(
                service.findByUsuarioUsername(authentication.getName()), EmpleadoDto.class));
    }

    @Operation(summary = "Registrar un empleado",
            description = "Crea la ficha y su cuenta con rol EMPLEADO. Envía username y password junto con los datos de la ficha.")
    @ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
    @PostMapping // 201 --> Created
    public ResponseEntity<EmpleadoDto> save(@RequestBody EmpleadoDto empleado) throws Exception{
        empleado.setIdEmpleado(null);
        Empleado obj = service.createWithAccount(
                modelMapper.map(empleado, Empleado.class),
                empleado.getUsername(),
                empleado.getPassword());
        return new ResponseEntity<>(modelMapper.map(obj, EmpleadoDto.class), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar un empleado",
            description = "Envía los datos de la ficha. Si la cuenta ya existe, omite password para conservar la contraseña actual.")
    @PutMapping("/{id}") // 200 ok
    public ResponseEntity<EmpleadoDto> update(@PathVariable Integer id, @RequestBody EmpleadoDto empleado) throws Exception{
        empleado.setIdEmpleado(id);
        Empleado obj = service.updateWithAccount(
                id,
                modelMapper.map(empleado, Empleado.class),
                empleado.getUsername(),
                empleado.getPassword());
        return ResponseEntity.ok(modelMapper.map(obj, EmpleadoDto.class));
    }

    @Operation(summary = "Eliminar un empleado")
    @ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
    @DeleteMapping("/{id}") // 204 no content
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) throws Exception{
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
