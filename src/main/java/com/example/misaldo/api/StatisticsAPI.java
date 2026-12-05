/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.misaldo.api;

import com.example.misaldo.controller.StatisticsController;
import com.example.misaldo.controller.UserController;
import com.example.misaldo.model.User;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Alejandro
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsAPI {

    private final StatisticsController statisticsController;
    private final UserController userController;

    public StatisticsAPI(
            StatisticsController statisticsController,
            UserController userController) {

        this.statisticsController = statisticsController;
        this.userController = userController;
    }

    @GetMapping("/user/{idUsuario}")
    public ResponseEntity<?> getStatistics(
            @PathVariable int idUsuario,
            Authentication authentication) {

        User user = userController.findByUsername(authentication.getName());

        if (user == null || user.getId() != idUsuario) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tienes permiso para consultar estas estadísticas");
        }

        Map<String, Object> statistics
                = statisticsController.getStatistics(idUsuario);

        return ResponseEntity.ok(statistics);
    }
}
