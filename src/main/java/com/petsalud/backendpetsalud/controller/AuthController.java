package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.petsalud.backendpetsalud.dto.AuthResponse;
import com.petsalud.backendpetsalud.dto.LoginRequest;
import com.petsalud.backendpetsalud.dto.RegistroRequest;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.security.JwtUtil;
import com.petsalud.backendpetsalud.security.LoginAttemptService;
import com.petsalud.backendpetsalud.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro de clientes e inicio de sesión. Son los únicos endpoints públicos de la API; el resto exige un token JWT.")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioService usuarioService;
    private final LoginAttemptService loginAttemptService;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
                          UsuarioService usuarioService, LoginAttemptService loginAttemptService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.loginAttemptService = loginAttemptService;
    }

    @Operation(summary = "Iniciar sesión",
            description = "Valida las credenciales y devuelve un token JWT (HS256, 1 hora de vigencia). Tras 5 intentos fallidos con el mismo correo e IP se bloquea el acceso por 15 minutos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token JWT, tipo Bearer, expiración, correo y rol", content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Correo con formato inválido o campos vacíos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"email: debe ser una dirección de correo electrónico con formato correcto\"}"))),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas (mensaje genérico)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"mensaje\": \"Credenciales invalidas\"}"))),
            @ApiResponse(responseCode = "429", description = "Demasiados intentos fallidos: acceso bloqueado temporalmente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 429", value = "{\"mensaje\": \"Demasiados intentos fallidos. Intenta nuevamente mas tarde.\"}")))
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        String ip = http.getRemoteAddr();

        if (loginAttemptService.estaBloqueado(req.email(), ip)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("mensaje", "Demasiados intentos fallidos. Intenta nuevamente mas tarde."));
        }
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password()));
            String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
            String token = jwtUtil.generarToken(auth.getName(), rol);
            loginAttemptService.registrarExito(req.email(), ip);
            return ResponseEntity.ok(new AuthResponse(token, "Bearer", jwtUtil.getExpirationMs(), auth.getName(), rol));
        } catch (AuthenticationException e) {
            loginAttemptService.registrarFallo(req.email(), ip);
            // Mensaje generico: no revela si el email existe (evita enumeracion de usuarios).
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Credenciales invalidas"));
        }
    }

    @Operation(summary = "Registrar un cliente",
            description = "Crea un usuario con rol CLIENTE. El rol no se toma del cuerpo de la solicitud. La respuesta no incluye la contraseña y los campos de texto se guardan con HTML escapado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente creado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o correo ya registrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"email: debe ser una dirección de correo electrónico con formato correcto\"}")))
    })
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registro(@Valid @RequestBody RegistroRequest req) {
        Usuario u = Usuario.builder()
                .email(req.email())
                .password(req.password())
                .nombre(req.nombre())
                .apellido(req.apellido())
                .telefono(req.telefono())
                .direccion(req.direccion())
                .rol(Rol.CLIENTE) // el rol nunca viene del cliente
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioResponse.de(usuarioService.registrarUsuario(u)));
    }
}
