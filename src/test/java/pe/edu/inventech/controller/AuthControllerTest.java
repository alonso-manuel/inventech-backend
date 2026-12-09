package pe.edu.inventech.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas del login REST con BCrypt y JWT, y de la protección de rutas por rol.
 * Usa la aplicación completa contra InventechDB y los usuarios semilla (clave Inventech2026*).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    private static final String CLAVE = "Inventech2026*";

    @Autowired
    private MockMvc mockMvc;

    private String cuerpoLogin(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    /** Hace login y devuelve el token JWT. */
    private String obtenerToken(String email) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin(email, CLAVE)))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(resultado.getResponse().getContentAsString());
        if (!m.find()) {
            throw new AssertionError("La respuesta del login no trae token");
        }
        return m.group(1);
    }

    @Test
    @DisplayName("Login correcto: 200 con token Bearer y rol ADMIN")
    void loginCorrecto() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin("admin@inventech.pe", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"));
    }

    @Test
    @DisplayName("Login con contraseña incorrecta: 401")
    void loginIncorrecto() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin("admin@inventech.pe", "ClaveIncorrecta1")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login con datos vacíos: 400 por validación")
    void loginInvalido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoLogin("", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Ruta protegida sin token: 401")
    void sinToken() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("ADMIN con token puede listar usuarios: 200")
    void adminListaUsuarios() throws Exception {
        String token = obtenerToken("admin@inventech.pe");
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("ALMACENERO no puede listar usuarios: 403")
    void almaceneroNoListaUsuarios() throws Exception {
        String token = obtenerToken("almacen@inventech.pe");
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
