package com.petsalud.backendpetsalud.documentacion;

import com.jayway.jsonpath.JsonPath;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Valida la documentación OpenAPI (/v3/api-docs, Swagger UI) y los enlaces HATEOAS de los endpoints
 * principales, incluyendo que los enlaces generados sean funcionales (se pueden seguir).
 * Usa MockMvc y una base H2 en memoria (perfil "test").
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("OpenAPI y HATEOAS: documentación y navegabilidad de la API")
class DocumentacionHateoasTest {

    private static final String CLAVE = "Clave12345";

    @Autowired private MockMvc mockMvc;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private MascotaRepository mascotaRepository;
    @Autowired private CitaRepository citaRepository;
    @Autowired private ExpedienteMedicoRepository expedienteRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private VentaRepository ventaRepository;
    @Autowired private RecompensaRepository recompensaRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Usuario admin;
    private Usuario veterinario;
    private Usuario cliente;
    private Mascota mascota;
    private Producto producto;
    private Cita cita;
    private ExpedienteMedico expediente;
    private Venta venta;
    private Recompensa recompensa;

    @BeforeEach
    void cargarDatos() {
        limpiar();
        admin = crearUsuario("admin@docs.cl", Rol.ADMIN);
        veterinario = crearUsuario("veterinario@docs.cl", Rol.VETERINARIO);
        cliente = crearUsuario("cliente@docs.cl", Rol.CLIENTE);
        mascota = mascotaRepository.save(Mascota.builder().nombre("Luna").especie("Gato").propietario(cliente).build());
        producto = productoRepository.save(Producto.builder().nombre("Collar-" + System.nanoTime())
                .descripcion("Collar antipulgas").precio(new BigDecimal("5990")).stock(10).categoria("Accesorios").build());
        cita = citaRepository.save(Cita.builder().fechaHora(LocalDateTime.now().plusDays(2)).estado("Agendada")
                .motivo("Control anual").mascota(mascota).veterinario(veterinario).build());
        expediente = expedienteRepository.save(ExpedienteMedico.builder().fecha(LocalDateTime.now())
                .descripcion("Control").diagnostico("Sano").tratamiento("Ninguno").mascota(mascota).veterinario(veterinario).build());
        venta = ventaRepository.save(Venta.builder().fecha(LocalDateTime.now()).total(new BigDecimal("5990"))
                .usuario(cliente).productos(new ArrayList<>(List.of(producto))).build());
        recompensa = recompensaRepository.save(Recompensa.builder().puntos(100).descripcion("Bienvenida")
                .fecha(LocalDateTime.now()).usuario(cliente).build());
    }

    @AfterEach
    void limpiar() {
        ventaRepository.deleteAll();
        recompensaRepository.deleteAll();
        expedienteRepository.deleteAll();
        citaRepository.deleteAll();
        productoRepository.deleteAll();
        mascotaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    private Usuario crearUsuario(String email, Rol rol) {
        return usuarioRepository.save(Usuario.builder().email(email).password(passwordEncoder.encode(CLAVE))
                .nombre("Nombre").apellido("Apellido").rol(rol).build());
    }

    private String token(Usuario usuario) throws Exception {
        String json = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + usuario.getEmail() + "\",\"password\":\"" + CLAVE + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");
        return "Bearer " + token;
    }

    private String obtener(String url, String token) throws Exception {
        return mockMvc.perform(get(url).header("Authorization", token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private String href(String json, String relacion) {
        String href = JsonPath.read(json, "$._links['" + relacion + "'].href");
        return href;
    }

    private ResultActions seguir(String href, String token) throws Exception {
        return mockMvc.perform(get(new URI(href)).header("Authorization", token));
    }

    // ======================= OpenAPI =======================

    @Test
    @DisplayName("/v3/api-docs es público y describe la API (título y versión)")
    void apiDocs_esPublicoYContieneInformacion() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value(containsString("PetSalud")))
                .andExpect(jsonPath("$.info.version").value("1.0.0"));
    }

    @Test
    @DisplayName("La especificación documenta los endpoints principales de cada entidad")
    void apiDocs_documentaLosEndpointsPrincipales() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/citas']").exists())
                .andExpect(jsonPath("$.paths['/api/citas/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/expedientes']").exists())
                .andExpect(jsonPath("$.paths['/api/expedientes/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/ventas']").exists())
                .andExpect(jsonPath("$.paths['/api/mascotas/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/productos']").exists())
                .andExpect(jsonPath("$.paths['/api/recompensas/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login']").exists());
    }

    @Test
    @DisplayName("Cada operación incluye resumen y respuestas documentadas (@Operation y @ApiResponses)")
    void apiDocs_operacionesConResumenYRespuestas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/citas'].get.summary").exists())
                .andExpect(jsonPath("$.paths['/api/citas'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/citas'].get.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/citas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/citas/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/ventas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/expedientes'].post.responses['201']").exists());
    }

    @Test
    @DisplayName("La especificación documenta los reportes y los recordatorios con sus respuestas")
    void apiDocs_documentaReportesYRecordatorios() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/reportes/productos-mas-vendidos'].get.summary").exists())
                .andExpect(jsonPath("$.paths['/api/reportes/productos-mas-vendidos'].get.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/reportes/reposicion-sugerida'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/recordatorios/citas'].post.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/recordatorios/citas'].post.responses['400']").exists());
    }

    @Test
    @DisplayName("Se declara el esquema de seguridad Bearer JWT")
    void apiDocs_declaraEsquemaBearerJwt() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"));
    }

    @Test
    @DisplayName("Las respuestas de error 400, 401 y 403 se documentan con el esquema uniforme ErrorRespuesta")
    void apiDocs_erroresUsanEsquemaUniforme() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/citas'].get.responses['403'].content['application/json'].schema['$ref']")
                        .value(containsString("ErrorRespuesta")))
                .andExpect(jsonPath("$.paths['/api/citas'].post.responses['400'].content['application/json'].schema['$ref']")
                        .value(containsString("ErrorRespuesta")))
                .andExpect(jsonPath("$.paths['/api/productos'].post.responses['401'].content['application/json'].schema['$ref']")
                        .value(containsString("ErrorRespuesta")));
    }

    @Test
    @DisplayName("Swagger UI es accesible sin token")
    void swaggerUi_esAccesible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("La API sigue protegida: sin token, /api/citas responde 401")
    void api_sigueProtegida() throws Exception {
        mockMvc.perform(get("/api/citas")).andExpect(status().isUnauthorized());
    }

    // ======================= HATEOAS =======================

    @Test
    @DisplayName("Producto: incluye enlaces self, catálogo, categoría, actualizar y eliminar")
    void producto_incluyeEnlaces() throws Exception {
        String json = obtener("/api/productos/" + producto.getId(), token(cliente));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "self"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "productos"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "categoria"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "actualizar"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "eliminar"));
    }

    @Test
    @DisplayName("Producto: el enlace self es funcional (se puede seguir)")
    void producto_enlaceSelfFuncional() throws Exception {
        String token = token(cliente);
        String json = obtener("/api/productos/" + producto.getId(), token);
        seguir(href(json, "self"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(producto.getNombre()));
    }

    @Test
    @DisplayName("Colección de productos: CollectionModel con _embedded y enlace self en cada elemento")
    void productos_coleccionConEnlaces() throws Exception {
        mockMvc.perform(get("/api/productos").header("Authorization", token(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.productos[0]._links.self.href").exists());
    }

    @Test
    @DisplayName("Crear un producto responde 201 con encabezado Location y enlaces HATEOAS")
    void crearProducto_devuelve201ConLocation() throws Exception {
        mockMvc.perform(post("/api/productos").header("Authorization", token(veterinario))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Shampoo-" + System.nanoTime() + "\",\"precio\":4500,\"stock\":5,\"categoria\":\"Higiene\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @DisplayName("Mascota: enlaces a propietario, citas y expedientes; sin colecciones anidadas en el JSON")
    void mascota_incluyeEnlacesRelacionados() throws Exception {
        String json = obtener("/api/mascotas/" + mascota.getId(), token(cliente));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "self"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "propietario"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "citas"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "expedientes"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "mascotas-propietario"));
        mockMvc.perform(get("/api/mascotas/" + mascota.getId()).header("Authorization", token(cliente)))
                .andExpect(jsonPath("$.citas").doesNotExist())
                .andExpect(jsonPath("$.expedientesMedicos").doesNotExist());
    }

    @Test
    @DisplayName("Mascota: el cliente propietario puede seguir los enlaces a sus citas y expedientes")
    void mascota_clienteSigueSuEnlaceDeCitas() throws Exception {
        String token = token(cliente);
        String json = obtener("/api/mascotas/" + mascota.getId(), token);
        seguir(href(json, "citas"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.citas[0]._links.self.href").exists());
        seguir(href(json, "expedientes"), token).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Cita: enlaces a mascota, veterinario, expedientes, acciones y colección")
    void cita_incluyeEnlaces() throws Exception {
        String json = obtener("/api/citas/" + cita.getId(), token(veterinario));
        for (String relacion : List.of("self", "citas", "mascota", "veterinario", "expedientes-mascota",
                "citas-mascota", "agenda-veterinario", "actualizar-estado", "cancelar")) {
            org.junit.jupiter.api.Assertions.assertNotNull(href(json, relacion), "Falta el enlace " + relacion);
        }
    }

    @Test
    @DisplayName("Cita: desde la cita se navega a la mascota, al veterinario y a los expedientes")
    void cita_navegacionEntreRecursos() throws Exception {
        String token = token(veterinario);
        String json = obtener("/api/citas/" + cita.getId(), token);
        seguir(href(json, "mascota"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Luna"));
        seguir(href(json, "veterinario"), token).andExpect(status().isOk());
        seguir(href(json, "expedientes-mascota"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.expedientes[0]._links.self.href").exists());
    }

    @Test
    @DisplayName("GET /api/citas: colección de citas con enlaces")
    void citas_coleccionConEnlaces() throws Exception {
        mockMvc.perform(get("/api/citas").header("Authorization", token(veterinario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.citas[0]._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.citas[0].estado").value("Agendada"));
    }

    @Test
    @DisplayName("GET /api/citas: un CLIENTE recibe 403")
    void citas_clienteRecibe403() throws Exception {
        mockMvc.perform(get("/api/citas").header("Authorization", token(cliente)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Expediente: enlaces a mascota, veterinario, historial y citas")
    void expediente_incluyeEnlaces() throws Exception {
        String json = obtener("/api/expedientes/" + expediente.getId(), token(veterinario));
        for (String relacion : List.of("self", "expedientes", "mascota", "veterinario", "expedientes-mascota", "citas-mascota")) {
            org.junit.jupiter.api.Assertions.assertNotNull(href(json, relacion), "Falta el enlace " + relacion);
        }
    }

    @Test
    @DisplayName("GET /api/expedientes: colección de registros con enlaces")
    void expedientes_coleccionConEnlaces() throws Exception {
        mockMvc.perform(get("/api/expedientes").header("Authorization", token(veterinario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.expedientes[0]._links.self.href").exists());
    }

    @Test
    @DisplayName("Venta: enlaces al cliente, a cada producto vendido y a las ventas del cliente")
    void venta_incluyeEnlaces() throws Exception {
        String token = token(veterinario);
        String json = obtener("/api/ventas/" + venta.getId(), token);
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "self"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "cliente"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "ventas-cliente"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "producto"));
        seguir(href(json, "producto"), token).andExpect(status().isOk());
        seguir(href(json, "ventas-cliente"), token).andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/ventas: el ADMIN obtiene la colección con enlaces")
    void ventas_adminObtieneColeccion() throws Exception {
        mockMvc.perform(get("/api/ventas").header("Authorization", token(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.ventas[0]._links.self.href").exists());
    }

    @Test
    @DisplayName("Recompensa: enlaces al cliente y a su historial de puntos")
    void recompensa_incluyeEnlaces() throws Exception {
        String token = token(veterinario);
        String json = obtener("/api/recompensas/" + recompensa.getId(), token);
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "self"));
        org.junit.jupiter.api.Assertions.assertNotNull(href(json, "usuario"));
        seguir(href(json, "recompensas-usuario"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.recompensas[0]._links.self.href").exists());
    }

    // ======================= Raíz de la API =======================

    @Test
    @DisplayName("Raíz de la API: el CLIENTE ve solo sus recursos, sin citas ni ventas globales")
    void raiz_clienteVeSusRecursos() throws Exception {
        mockMvc.perform(get("/api").header("Authorization", token(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.productos.href").exists())
                .andExpect(jsonPath("$._links['mascotas-propias'].href").exists())
                .andExpect(jsonPath("$._links.documentacion.href").exists())
                .andExpect(jsonPath("$._links.citas").doesNotExist())
                .andExpect(jsonPath("$._links.ventas").doesNotExist());
    }

    @Test
    @DisplayName("Raíz de la API: el ADMIN ve citas, expedientes, ventas y usuarios")
    void raiz_adminVeTodo() throws Exception {
        mockMvc.perform(get("/api").header("Authorization", token(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$._links.citas.href").exists())
                .andExpect(jsonPath("$._links.expedientes.href").exists())
                .andExpect(jsonPath("$._links.ventas.href").exists())
                .andExpect(jsonPath("$._links.usuarios.href").exists());
    }

    @Test
    @DisplayName("Raíz de la API: sin token responde 401")
    void raiz_sinTokenRecibe401() throws Exception {
        mockMvc.perform(get("/api")).andExpect(status().isUnauthorized());
    }
}
