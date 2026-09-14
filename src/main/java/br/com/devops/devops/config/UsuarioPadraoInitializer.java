package br.com.devops.devops.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.devops.devops.entity.Usuario;
import br.com.devops.devops.repository.UsuarioRepository;

@Component
public class UsuarioPadraoInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        criarSeNaoExistir("Administrador", "admin@devops.com", "admin", "admin123", "ADMIN");
        criarSeNaoExistir("Cliente", "cliente@devops.com", "cliente", "cliente123", "USER");
    }

    private void criarSeNaoExistir(String nome, String email, String login, String senha, String perfil) {
        if (usuarioRepository.findByLoginUsuario(login).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(nome);
        usuario.setEmailUsuario(email);
        usuario.setLoginUsuario(login);
        usuario.setSenhaUsuario(passwordEncoder.encode(senha));
        usuario.setRoleUsuario(perfil);
        usuarioRepository.save(usuario);
        System.out.println("Usuário padrão criado: " + login + " (" + perfil + ")");
    }
}

