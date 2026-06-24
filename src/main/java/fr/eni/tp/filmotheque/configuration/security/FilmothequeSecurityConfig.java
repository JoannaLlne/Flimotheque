package fr.eni.tp.filmotheque.configuration.security;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class FilmothequeSecurityConfig {
	//protected final Log logger = LogFactory.getLog(getClass());
	
	private static final String SELECT_USER = "SELECT email, password, 1 FROM membre WHERE email = ?";
	private static final String SELECT_ROLES = "SELECT m.email, r.role FROM membre m INNER JOIN roles r" + "ON r.is_admin = m.admin WHERE m.email = ?";

	@Bean
 // Récupération des informations utilisateurs en base de données avec UsersDetailsManager
	UserDetailsManager userDetailsManager(DataSource dataSource) {
		// Cet objet permet d'accéder aux données utilisateurs et rôle(s) en base alimenter par DataSource
		JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);
		// On se sert ensuite de cette variable pour aller récupérer email et password
		jdbcUserDetailsManager.setUsersByUsernameQuery(SELECT_USER);
		jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(SELECT_ROLES);

		return jdbcUserDetailsManager;
	}

// FILTRE DE SECURITE
// Restriction des URLs selon la connexion utilisateur et leurs rôles
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> {
			auth
				// Permettre à tout le monde d'aller sur la page d'accueil
				.requestMatchers("/").permitAll()
				
				// Permettre à tout le monde d'accéder à l'URL racine
				.requestMatchers("/*").permitAll()
				
				// Permettre à tous les utilisateurs d'afficher correctement les images et la css
				.requestMatchers("/css/*").permitAll()
				.requestMatchers("/images/*").permitAll()
				
				// Seul un ADMIN peut créer un Genre
				.requestMatchers(HttpMethod.GET, "/genres").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/genres").hasRole("ADMIN")
				
				// Permettre à tous les rôle d'accéder à la liste des films et leur détail
				.requestMatchers(HttpMethod.GET, "/films").permitAll()
				.requestMatchers(HttpMethod.GET, "/films/detail").permitAll()
				
				// restreindre la manipulation de l'url detail sur Get et Post et rôle MEMBRE
				.requestMatchers(HttpMethod.GET, "/session")
				.hasAnyRole("FORMATEUR", "ADMIN")
				.requestMatchers(HttpMethod.POST, "/cloture")
				.hasAnyRole("FORMATEUR", "ADMIN")
				.requestMatchers(HttpMethod.POST, "/avis/creer")
				.hasAnyRole("FORMATEUR", "ADMIN")
				// restreindre la manipulation des URLs formateurs/creer et contexte/SessionEtRequest au rôle ADMIN
				.requestMatchers("/film/creer")
				.hasRole("ADMIN");
			
				// Permettre à tout le monde d'accéder à la page de login
				http.formLogin(Customizer.withDefaults());

			// Toutes autres url et méthodes HTTP ne sont pas permises si non authentifié
			auth.anyRequest().authenticated();
		});
		
        //Customiser un formulaire
        http.formLogin(form -> {
            form.loginPage("/login").permitAll()
            // Si succès, arrivé sur cette page
            .defaultSuccessUrl("/films").permitAll();
        });
        
        // Logout --> vider la session et le contexte de sécurité
        http.logout(logout -> logout
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .deleteCookies("JSESSIONID")
            .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/logout"))
            .logoutSuccessUrl("/")
            .permitAll() 
        );

		return http.build();
	}
}
