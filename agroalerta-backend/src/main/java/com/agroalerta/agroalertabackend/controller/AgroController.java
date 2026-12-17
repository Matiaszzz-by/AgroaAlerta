package com.agroalerta.agroalertabackend.controller;

import com.agroalerta.agroalertabackend.model.*;
import com.agroalerta.agroalertabackend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AgroController {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private SensorRepository sensorRepo;
    @Autowired private ActuadorRepository actuadorRepo;
    @Autowired private AlertaRepository alertaRepo;

    // 1. LOGIN -> POST /api/auth/login
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String user = credenciales.get("usuario");
        String pass = credenciales.get("password");

        if (user == null || pass == null || user.isBlank() || pass.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "mensaje", "Campos vacíos"));
        }

        Optional<Usuario> encontrado = usuarioRepo.findByUsuarioAndPassword(user.trim(), pass.trim());
        if (encontrado.isPresent()) {
            return ResponseEntity.ok(encontrado.get());
        }
        return ResponseEntity.status(401).body(Map.of("ok", false, "mensaje", "Usuario o contraseña incorrectos"));
    }

    // 2. REGISTRO -> POST /api/auth/register
    @PostMapping("/auth/register")
    public ResponseEntity<?> registrar(@RequestBody Usuario nuevo) {
        if (usuarioRepo.existsByUsuario(nuevo.getUsuario())) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "mensaje", "El usuario ya existe"));
        }
        if (nuevo.getRol() == null || nuevo.getRol().isBlank()) {
            nuevo.setRol("SUPERVISOR");
        } else {
            nuevo.setRol(nuevo.getRol().toUpperCase());
        }
        usuarioRepo.save(nuevo);
        return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Usuario registrado correctamente"));
    }

    // 3. USUARIOS -> GET /api/usuarios y PUT /api/usuarios/{id}/rol
    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAll();
    }

    @PutMapping("/usuarios/{id}/rol")
    public ResponseEntity<?> cambiarRol(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return usuarioRepo.findById(id).map(u -> {
            String nuevoRol = body.get("rol");
            if (nuevoRol != null && !nuevoRol.isBlank()) {
                u.setRol(nuevoRol.toUpperCase());
                usuarioRepo.save(u);
            }
            return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Rol actualizado"));
        }).orElse(ResponseEntity.notFound().build());
    }

    // 4. SENSORES -> GET /api/sensores y PUT /api/sensores/{id}/estado
    @GetMapping("/sensores")
    public List<Sensor> listarSensores() {
        return sensorRepo.findAll();
    }

    @PutMapping("/sensores/{id}/estado")
    public ResponseEntity<Sensor> actualizarEstadoSensor(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return sensorRepo.findById(id).map(s -> {
            if (body.containsKey("estado")) {
                s.setEstado(body.get("estado"));
                sensorRepo.save(s);
            }
            return ResponseEntity.ok(s);
        }).orElse(ResponseEntity.notFound().build());
    }

    // 5. ACTUADORES -> GET /api/actuadores y PUT /api/actuadores/{id}/estado
    @GetMapping("/actuadores")
    public List<Actuador> listarActuadores() {
        return actuadorRepo.findAll();
    }

    @PutMapping("/actuadores/{id}/estado")
    public ResponseEntity<Actuador> cambiarEstadoActuador(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        return actuadorRepo.findById(id).map(a -> {
            if (body.containsKey("activo")) {
                a.setActivo(body.get("activo"));
                actuadorRepo.save(a);
            }
            return ResponseEntity.ok(a);
        }).orElse(ResponseEntity.notFound().build());
    }

    // 6. ALERTAS -> GET /api/alertas
    @GetMapping("/alertas")
    public List<Alerta> listarAlertas() {
        return alertaRepo.findAll();
    }

    @PostMapping("/alertas")
    public Alerta crearAlerta(@RequestBody Alerta alerta) {
        if (alerta.getHora() == null || alerta.getHora().isEmpty()) {
            alerta.setHora(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        return alertaRepo.save(alerta);
    }

    @DeleteMapping("/alertas/{id}")
    public ResponseEntity<?> eliminarAlerta(@PathVariable Integer id) {
        if (alertaRepo.existsById(id)) {
            alertaRepo.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // NUEVO: Actualizar todos los datos de un sensor (reparación / calibración) -> PUT /api/sensores/{id}
    @PutMapping("/sensores/{id}")
    public ResponseEntity<Sensor> actualizarSensor(@PathVariable Integer id, @RequestBody Sensor sensorActualizado) {
        return sensorRepo.findById(id).map(s -> {
            if (sensorActualizado.getTemperatura() != null) {
                s.setTemperatura(sensorActualizado.getTemperatura());
            }
            if (sensorActualizado.getHumedadRelativa() != null) {
                s.setHumedadRelativa(sensorActualizado.getHumedadRelativa());
            }
            if (sensorActualizado.getHumedadSuelo() != null) {
                s.setHumedadSuelo(sensorActualizado.getHumedadSuelo());
            }
            if (sensorActualizado.getRadiacionSolar() != null) {
                s.setRadiacionSolar(sensorActualizado.getRadiacionSolar());
            }
            if (sensorActualizado.getNivelEstanque() != null) {
                s.setNivelEstanque(sensorActualizado.getNivelEstanque());
            }
            if (sensorActualizado.getCaudal() != null) {
                s.setCaudal(sensorActualizado.getCaudal());
            }
            if (sensorActualizado.getEstado() != null && !sensorActualizado.getEstado().isBlank()) {
                s.setEstado(sensorActualizado.getEstado());
            }
            return ResponseEntity.ok(sensorRepo.save(s));
        }).orElse(ResponseEntity.notFound().build());
    }
}