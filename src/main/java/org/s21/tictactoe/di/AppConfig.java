package org.s21.tictactoe.di;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.s21.tictactoe.datasource.model.GameEntity;
import org.s21.tictactoe.datasource.model.RoleEntity;
import org.s21.tictactoe.datasource.model.UserEntity;
import org.s21.tictactoe.datasource.model.UserRole;
import org.s21.tictactoe.datasource.repository.GameRepository;
import org.s21.tictactoe.datasource.repository.RoleRepository;
import org.s21.tictactoe.datasource.repository.UserRepository;
import org.s21.tictactoe.domain.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.Random;
import java.util.UUID;

@Configuration
public class AppConfig {
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Value("${app.secret}")
    private String secret;

    @Bean
    public AuthorizationService authorizationService() {
        return new AuthorizationService(userService(),
                new JwtProvider(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret))));
    }

    @Bean
    public DomainService domainService() {
        var users = new ArrayList<UserEntity>();
        var roles = new ArrayList<RoleEntity>();
        var prng = new Random();
        var passwordEncoder = new BCryptPasswordEncoder();
        String state;
        roles.add(new RoleEntity(UserRole.USER));
        roleRepository.saveAll(roles);
        userRepository.save(new UserEntity(DomainService.computerUuid, "computer", "computer", roles));
        for (int i = 0; i < 9; i++)
            users.add(new UserEntity(UUID.fromString("00000000-0000-0000-0000-00000000000" + (i + 1)),
                    "user" + (i + 1), passwordEncoder.encode("user" + (i + 1)), roles));
        userRepository.saveAll(users);
        for (int i = 0, x, o; i < 40; i++) {
            x = prng.nextInt(9);
            do
                o = prng.nextInt(9);
            while (o == x);
            state = switch (prng.nextInt(6)) {
                case 1 -> "Win by the player with the UUID 00000000-0000-0000-0000-00000000000" + (x + 1);
                case 2 -> "Win by the player with the UUID 00000000-0000-0000-0000-00000000000" + (o + 1);
                case 3 -> "Turn of the player with the UUID 00000000-0000-0000-0000-00000000000" + (x + 1);
                case 4 -> "Turn of the player with the UUID 00000000-0000-0000-0000-00000000000" + (o + 1);
                case 5 -> "Waiting for players";
                default -> "Draw";
            };
            gameRepository.save(new GameEntity(UUID.fromString("00000000-0000-0000-0000-0000000000" + (i + 10)),
                    "[[0,0,0],[0,0,0],[0,0,0]]", state, users.get(x), users.get(o)
            ));
        }
        return new DomainService(gameRepository, userService());
    }

    @Bean
    public UserService userService() {
        return new UserService(userRepository, roleRepository);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        return http.csrf(AbstractHttpConfigurer::disable)
                .securityMatcher("/game/**", "/user/**")
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .addFilterBefore(new AuthFilter(new JwtProvider(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)))),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}