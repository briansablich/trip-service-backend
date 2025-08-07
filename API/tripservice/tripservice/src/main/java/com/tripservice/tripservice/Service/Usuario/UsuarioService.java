package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Dto.UsuarioDto;
import com.tripservice.tripservice.Entity.Usuario;
import com.tripservice.tripservice.Mapper.UsuarioMapper;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements IUsuarioService{

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioMapper = usuarioMapper;
    }

    public void registrarUsuario(UsuarioDto dto) {
        Usuario u =  usuarioMapper.toEntity(dto);
        u.setContrasenia(passwordEncoder.encode(dto.getContrasenia())); //hasheo
        System.out.println(u.getContrasenia()); //prueba
        usuarioRepository.save(u);
    }

    @Override
    public boolean loguear(String email, String contraseniaIngresada) {
        Usuario u = (Usuario) usuarioRepository.findByEmail(email);
        if (u == null) {
            System.out.println("Usuario no encontrado");
            return false;
        } else return passwordEncoder.matches(contraseniaIngresada, u.getContrasenia());
    }
}
