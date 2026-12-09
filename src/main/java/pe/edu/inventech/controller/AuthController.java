package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inventech.dto.LoginRequest;
import pe.edu.inventech.dto.LoginResponse;
import pe.edu.inventech.dto.UsuarioResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión con JWT")
public class AuthController {

    private final AuthService authService;
    private final UsuarioActual usuarioActual;

    public AuthController(AuthService authService, UsuarioActual usuarioActual) {
        this.authService = authService;
        this.usuarioActual = usuarioActual;
    }

    @PostMapping("/login")
    @SecurityRequirements   // este endpoint es público: no requiere token
    @Operation(summary = "Iniciar sesión", description = "Valida correo y contraseña (BCrypt) y devuelve un token JWT")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "401", description = "Credenciales inválidas",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest.getRemoteAddr()));
    }

    @GetMapping("/perfil")
    @Operation(summary = "Datos del usuario autenticado")
    public ResponseEntity<UsuarioResponse> perfil() {
        return ResponseEntity.ok(authService.perfil(usuarioActual.id()));
    }
}
