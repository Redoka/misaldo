package com.example.misaldo.api;

import com.example.misaldo.controller.PeriodController;
import com.example.misaldo.controller.SalaryController;
import com.example.misaldo.controller.UserController;
import com.example.misaldo.model.User;
import com.example.misaldo.model.budget;
import com.example.utiles.JsonUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Alejandro
 */
@RestController
@RequestMapping("/periods")
public class PeriodAPI {

    private final PeriodController periodController;
    private final SalaryController salaryController;
    private final UserController userController;

    public PeriodAPI(PeriodController periodController, SalaryController salaryController, UserController userController) {
        this.periodController = periodController;
        this.salaryController = salaryController;
        this.userController = userController;
    }

    // Obtener todos los presupuestos de un usuario
    @GetMapping("/period/{idUsuario}")
    public String getPeriods(@PathVariable int idUsuario) {

        JsonUtil ju = new JsonUtil();

        return ju.toPrettyJson(
                periodController.getPeriods(idUsuario)
        );
    }

    // Obtener un presupuesto concreto
    @GetMapping("/period/{id}/{idUsuario}")
    public String getPeriodById(
            @PathVariable int id,
            @PathVariable int idUsuario) {

        JsonUtil ju = new JsonUtil();

        return ju.toPrettyJson(
                periodController.getPeriodById(idUsuario, id)
        );
    }

    // Crear o actualizar un periodo
    @PostMapping("/save")
    public ResponseEntity<String> setPeriod(
            @RequestBody budget period,
            Authentication authentication) {

        User user = userController.findByUsername(authentication.getName());

        period.getIdSalario().setIdUsuario(user);

        if (period.getIdSalario().getFechaCobrado() != null && period.getIdSalario().getFechaCobrado().trim().isEmpty()) {
            period.getIdSalario().setFechaCobrado(null);
        }

        int idSTemp = salaryController.getSalarieId(period.getIdSalario());

        if (idSTemp != 0) {
            period.getIdSalario().setId(idSTemp);
        }

        if (period.getIdSalario().getId() == 0) {
            salaryController.setSalary(period.getIdSalario());
        }

        boolean saved = periodController.setPeriod(period);

        if (saved) {
            return ResponseEntity.ok("Presupuesto guardado correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("No se ha podido guardar el presupuesto");
    }

    // Eliminar un presupuesto
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePeriod(@PathVariable int id) {

        boolean deleted = periodController.deletePeriod(id);

        if (deleted) {
            return ResponseEntity.ok("Presupuesto eliminado correctamente");
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("No se ha encontrado el presupuesto");
    }
}
