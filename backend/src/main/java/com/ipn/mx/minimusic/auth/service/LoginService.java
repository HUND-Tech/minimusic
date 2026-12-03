package com.ipn.mx.minimusic.auth.service;

import com.ipn.mx.minimusic.auth.domain.LoginSys;
import com.ipn.mx.minimusic.auth.dto.CredencialesDTO;
import com.ipn.mx.minimusic.auth.dto.LoginDTO;
import com.ipn.mx.minimusic.auth.dto.LoginRequest;
import com.ipn.mx.minimusic.auth.dto.SesionDTO;
import com.ipn.mx.minimusic.auth.repository.LoginSysRepository;
import com.ipn.mx.minimusic.comun.CredencialesInvalidasException;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.ipn.mx.minimusic.persona.service.PersonaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoginService {

    private final LoginSysRepository repository;
    private final PersonaService personaService;
    private final PasswordHasher hasher;

    public LoginService(LoginSysRepository repository, PersonaService personaService, PasswordHasher hasher) {
        this.repository = repository;
        this.personaService = personaService;
        this.hasher = hasher;
    }

    /** Valida usuario y contrasena y devuelve los datos de la persona y su rol. */
    @Transactional(readOnly = true)
    public SesionDTO iniciarSesion(CredencialesDTO credenciales) {
        LoginSys login = repository.findByUsuarioIgnoreCase(credenciales.usuario().trim())
                .filter(l -> hasher.coincide(credenciales.password(), l.getPasswordH()))
                .orElseThrow(CredencialesInvalidasException::new);
        Persona p = login.getPersona();
        return new SesionDTO(p.getIdPersona(), login.getUsuario(), p.getNombreVisible(), p.getEmail(),
                p.getRol().getIdRol(), p.getRol().getNombreRol());
    }

    @Transactional(readOnly = true)
    public List<LoginDTO> listar() {
        return repository.findAllByOrderByIdLogin().stream().map(LoginDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public LoginDTO obtener(Integer id) {
        return LoginDTO.of(buscar(id));
    }

    @Transactional
    public LoginDTO crear(LoginRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("La contrasena es obligatoria al crear la cuenta");
        }
        LoginSys l = new LoginSys();
        l.setUsuario(req.usuario().trim());
        l.setPasswordH(hasher.hash(req.password()));
        l.setPersona(personaService.buscar(req.idPersona()));
        return LoginDTO.of(repository.saveAndFlush(l));
    }

    @Transactional
    public LoginDTO actualizar(Integer id, LoginRequest req) {
        LoginSys l = buscar(id);
        l.setUsuario(req.usuario().trim());
        if (req.password() != null && !req.password().isBlank()) {
            l.setPasswordH(hasher.hash(req.password()));
        }
        l.setPersona(personaService.buscar(req.idPersona()));
        return LoginDTO.of(repository.saveAndFlush(l));
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private LoginSys buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cuenta de acceso", id));
    }
}
