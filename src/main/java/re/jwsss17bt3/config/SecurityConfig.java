package re.jwsss17bt3.config;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        var po = User.builder()
                .username("po_user")
                .password(encoder.encode("123456"))
                .roles("PO")
                .build();

        var sm = User.builder()
                .username("sm_user")
                .password(encoder.encode("123456"))
                .roles("SM")
                .build();

        var dev = User.builder()
                .username("dev_user")
                .password(encoder.encode("123456"))
                .roles("DEV")
                .build();

        var qa = User.builder()
                .username("qa_user")
                .password(encoder.encode("123456"))
                .roles("QA")
                .build();

        return new InMemoryUserDetailsManager(po, sm, dev, qa);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> {});

        return http.build();
    }
}

