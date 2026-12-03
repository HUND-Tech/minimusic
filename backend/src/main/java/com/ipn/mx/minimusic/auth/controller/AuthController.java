package com.ipn.mx.minimusic.auth.controller;

import com.ipn.mx.minimusic.auth.dto.CredencialesDTO;
import com.ipn.mx.minimusic.auth.dto.LoginDTO;
import com.ipn.mx.minimusic.auth.dto.LoginRequest;
import com.ipn.mx.minimusic.auth.dto.SesionDTO;
import com.ipn.mx.minimusic.auth.service.LoginService;
import com.ipn.mx.minimusic.comun.ErrorDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Acceso", description = "Inicio de sesion y CRUD de cuentas (tabla login_sys)")
public class AuthController {

    private final LoginService service;

    public AuthController(LoginService service) {
        this.service = service;
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Inicia sesion con usuario y contrasena",
            description = "Usuarios de prueba: admin.carlos / admin000 (Administrador), "
                    + "diego.marroquin / eval1234 (Evaluador A&R), nova.ray / pass1234 (Artista)")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "401", description = "Usuario o contrasena incorrectos",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public SesionDTO login(@Valid @RequestBody CredencialesDTO credenciales) {
        return service.iniciarSesion(credenciales);
    }

    @GetMapping("/logins")
    @Operation(summary = "Lista las cuentas de acceso (sin contrasenas)")
    public List<LoginDTO> listar() {
        return service.listar();
    }

    @GetMapping("/logins/{id}")
    @Operation(summary = "Obtiene una cuenta de acceso")
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public LoginDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping("/logins")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea la cuenta de acceso de una persona")
    @ApiResponse(responseCode = "201", description = "Creada")
    @ApiResponse(responseCode = "409", description = "El usuario ya existe o la persona ya tiene cuenta",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public LoginDTO crear(@Valid @RequestBody LoginRequest request) {
        return service.crear(request);
    }

    @PutMapping("/logins/{id}")
    @Operation(summary = "Cambia el usuario y, si se envia, la contrasena")
    public LoginDTO actualizar(@PathVariable Integer id, @Valid @RequestBody LoginRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/logins/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una cuenta de acceso")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
