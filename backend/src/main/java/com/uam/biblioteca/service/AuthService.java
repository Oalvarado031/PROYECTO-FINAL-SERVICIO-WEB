package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.AuthDtos.*;
import com.uam.biblioteca.exception.RecursoNoEncontradoException;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.Rol;
import com.uam.biblioteca.model.Usuario;
import com.uam.biblioteca.repository.UsuarioRepository;
import com.uam.biblioteca.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager manager;
    private final TokenService tokens;
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public AuthService(AuthenticationManager manager, TokenService tokens, UsuarioRepository repo, PasswordEncoder encoder) {
        this.manager = manager;
        this.tokens = tokens;
        this.repo = repo;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Authentication auth = manager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        return new LoginResponse(tokens.crearToken(auth), "Bearer", tokens.expiracionSegundos(), perfil(auth.getName()));
    }

    /** Registro público: siempre crea usuarios con rol LECTOR. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        if (repo.existsByUsername(req.username())) throw new ReglaNegocioException("El usuario ya existe");
        if (repo.existsByEmail(req.email())) throw new ReglaNegocioException("El correo ya está registrado");
        Usuario u = repo.save(new Usuario(req.username(), encoder.encode(req.password()),
                req.nombreCompleto(), req.email(), Rol.LECTOR));
        return Mapper.usuario(u);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String username) {
        return repo.findByUsername(username).map(Mapper::usuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return repo.findAll().stream().map(Mapper::usuario).toList();
    }
}
