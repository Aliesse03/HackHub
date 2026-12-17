package it.unicam.hackhub.config;

import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Chi può fare cosa (UC02 Registrati, UC03 Accedi).
 * Accesso con HTTP Basic: ogni richiesta porta email e password; le password sono salvate cifrate con BCrypt.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtri(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())                          // API REST senza form: niente CSRF
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.POST, "/api/auth/registrazione").permitAll()  // UC02
                        .requestMatchers(HttpMethod.GET, "/api/hackathon").permitAll()            // UC01: anche il Visitatore
                        .requestMatchers("/api/auth/accesso").authenticated()                      // UC03: utenti e staff
                        .requestMatchers("/api/staff/**").hasRole("STAFF")                         // solo lo staff
                        .anyRequest().hasRole("UTENTE"))                                          // il resto: utenti registrati
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Spring Security chiede qui "chi è questa email?": la cerchiamo prima tra gli utenti, poi nello staff. */
    @Bean
    public UserDetailsService utenti(UtenteRepository utenteRepository, StaffRepository staffRepository) {
        return email -> utenteRepository.findByEmail(email)
                .map(u -> User.withUsername(u.getEmail()).password(u.getPassword()).roles("UTENTE").build())
                .or(() -> staffRepository.findByEmail(email)
                        .map(m -> User.withUsername(m.getEmail()).password(m.getPassword()).roles("STAFF").build()))
                .orElseThrow(() -> new UsernameNotFoundException("Credenziali non valide"));
    }
}