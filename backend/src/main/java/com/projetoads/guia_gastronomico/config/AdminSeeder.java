package com.projetoads.guia_gastronomico.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;

/**
 * Garante que exista o usuário MASTER quando a aplicação sobe, usando ADMIN_EMAIL/ADMIN_PASSWORD.
 * Se o e-mail já estiver cadastrado (ex.: banco antigo em que ele era ADMIN), só promove;
 * senão cria. O cadastro público nunca gera ADMIN/MASTER.
 *
 * USO DE INTERFACE: CommandLineRunner é uma interface do Spring Boot com um único
 * método, run(). Ao implementá-la, o Spring chama run() automaticamente logo
 * depois de iniciar o contexto. É o ponto natural para "dados iniciais".
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${app.admin.email}") String adminEmail,
                       @Value("${app.admin.password}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.MASTER)) {
            return;
        }
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("Nenhum MASTER existe e ADMIN_EMAIL/ADMIN_PASSWORD estão vazios; nenhum master foi criado.");
            return;
        }
        String email = adminEmail.toLowerCase().trim();
        users.findByEmail(email).ifPresentOrElse(
                existing -> {
                    users.updateRole(existing.id(), Role.MASTER);
                    log.info("Usuário {} promovido a MASTER", email);
                },
                () -> {
                    users.insert(User.newUser("Administrador", email, encoder.encode(adminPassword), Role.MASTER));
                    log.info("MASTER inicial criado: {}", email);
                });
    }
}
