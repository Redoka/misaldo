package com.example.misaldo.api;

import com.example.misaldo.controller.UserController;
import com.example.misaldo.jwt.JwtService;
import com.example.misaldo.model.User;
import com.example.utiles.JsonUtil;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Alejandro
 */
@RestController
@RequestMapping("/users")
public class UserAPI {

    private final UserController userController;
    private final JwtService jw;

    public UserAPI(UserController userController, JwtService jw) {
        this.userController = userController;
        this.jw = jw;
    }

    @GetMapping("user/{id}")
    public String getUserById(@PathVariable int id) {
        JsonUtil ju = new JsonUtil();
        return ju.toPrettyJson(userController.getUserById(id));
    }

    @PostMapping("login")
    public ResponseEntity<?> login(@RequestBody User user) {

        User loggedUser = userController.login(user);

        System.out.println("Usuario encontrado: " + (loggedUser != null));

        if (loggedUser != null) {
            String token = jw.generateToken(loggedUser);

            System.out.println("Token generado: " + (token != null && !token.isEmpty()));

            return ResponseEntity.ok(token);
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Usuario o contraseña incorrectos");
    }

    @PostMapping("register")
    public ResponseEntity<String> register(@RequestBody User user) {

        boolean registered = userController.register(user);

        if (registered) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Usuario registrado correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("No se ha podido registrar el usuario");
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateUser(@RequestBody User user) {

        boolean updated = userController.updateUser(user);

        if (updated) {
            return ResponseEntity.ok("Usuario actualizado correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("No se ha podido actualizar el usuario");
    }

    @PutMapping("/update-password")
    public ResponseEntity<String> updatePassword(@RequestBody Map<String, String> data) {

        int id = Integer.parseInt(data.get("id"));
        String currentPassword = data.get("currentPassword");
        String newPassword = data.get("newPassword");

        boolean updated = userController.updatePassword(id, currentPassword, newPassword);

        if (updated) {
            return ResponseEntity.ok("Contraseña actualizada correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("La contraseña actual es incorrecta o no se ha podido actualizar");
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {

        boolean deleted = userController.deleteUser(id);

        if (deleted) {
            return ResponseEntity.ok("Usuario eliminado correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("No se ha encontrado el usuario");
    }

}
