package com.decolatech.easytravel.config.auth;

import com.decolatech.easytravel.common.Resposta;
import com.decolatech.easytravel.config.security.TokenService;
import com.decolatech.easytravel.domain.user.dto.AuthenticationDTO;
import com.decolatech.easytravel.domain.user.dto.LoginResponseDTO;
import com.decolatech.easytravel.domain.user.dto.RegisterDTO;
import com.decolatech.easytravel.domain.user.dto.UserDTO;
import com.decolatech.easytravel.domain.user.entity.User;
import com.decolatech.easytravel.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    private Resposta resposta;

    @PostMapping("/login")
    public ResponseEntity login (@RequestBody @Valid AuthenticationDTO data) {
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.password());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        var token = tokenService.generateToken((User) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));

    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterDTO data) {
        if (this.userRepository.findByLoginEmail(data.email()) != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Resposta(400, "Erro! Esse e-mail já está cadastrado"));
        }
//        if (this.userRepository.findByCpf(data.cpf()) != null) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body(new Resposta(400, "Erro! Esse CPF já cadastrado!"));
//        }

        String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        User user = new User(data.name(), data.email(),data.cpf(),data.passport(), encryptedPassword, data.telephone(), data.role());
        this.userRepository.save(user);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
