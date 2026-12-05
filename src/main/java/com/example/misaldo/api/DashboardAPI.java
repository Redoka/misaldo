package com.example.misaldo.api;

import com.example.misaldo.controller.DashboardController;
import com.example.misaldo.controller.UserController;
import com.example.misaldo.model.User;
import com.example.utiles.JsonUtil;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardAPI {

    private final DashboardController dashboardController;
    private final UserController userController;

    public DashboardAPI(
            DashboardController dashboardController,
            UserController userController) {

        this.dashboardController = dashboardController;
        this.userController = userController;
    }

    @GetMapping
    public ResponseEntity<String> getDashboard(
            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario no autenticado");
        }

        String username = authentication.getName();

        User user = userController.findByUsername(username);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario no encontrado");
        }

        Map<String, Object> resultado
                = dashboardController.getDashboard(user.getId());

        JsonUtil ju = new JsonUtil();

        return ResponseEntity.ok(ju.toPrettyJson(resultado));
    }
}
