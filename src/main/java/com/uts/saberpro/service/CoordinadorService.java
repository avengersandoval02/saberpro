package com.uts.saberpro.service;

import com.uts.saberpro.model.Coordinador;
import com.uts.saberpro.model.Usuario;
import com.uts.saberpro.repository.CoordinadorRepository;
import com.uts.saberpro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CoordinadorService {

    private final CoordinadorRepository coordinadorRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Coordinador> listarTodos() {
        return coordinadorRepository.findAll();
    }

    public List<Coordinador> listarActivos() {
        return coordinadorRepository.findByActivoTrue();
    }

    public Optional<Coordinador> buscarPorId(Long id) {
        return coordinadorRepository.findById(id);
    }

    public Optional<Coordinador> buscarPorCorreo(String correo) {
        return coordinadorRepository.findByCorreo(correo);
    }

    public Coordinador crear(Coordinador coordinador) {
        if (usuarioRepository.existsByCorreo(coordinador.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
        }
        if (usuarioRepository.existsByNumeroDocumento(coordinador.getNumeroDocumento())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese documento");
        }
        coordinador.setRol(Usuario.Rol.COORDINADOR);
        coordinador.setActivo(true);
        coordinador.setPassword(passwordEncoder.encode(coordinador.getPassword()));
        return coordinadorRepository.save(coordinador);
    }

    public Coordinador actualizar(Coordinador coordinador) {
        return coordinadorRepository.save(coordinador);
    }

    public void desactivar(Long id) {
        coordinadorRepository.findById(id).ifPresent(c -> {
            c.setActivo(false);
            coordinadorRepository.save(c);
        });
    }

    public void activar(Long id) {
        coordinadorRepository.findById(id).ifPresent(c -> {
            c.setActivo(true);
            coordinadorRepository.save(c);
        });
    }
}
