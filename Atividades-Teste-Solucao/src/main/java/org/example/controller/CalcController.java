package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.models.CalcRequest;
import org.example.models.CalcResponse;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Calculadora simples")
@RestController
@RequestMapping("/api/calc")
public class CalcController {

    @Operation(summary = "Executa uma operação matemática simples entre dois valores")
    @PostMapping
    public CalcResponse calculate(@RequestBody CalcRequest req) {
        double result;
        switch (req.op()) {
            case "+" -> result = req.a() + req.b();
            case "-" -> result = req.a() - req.b();
            case "*" -> result = req.a() * req.b();
            case "/" -> {
                if (req.b() == 0) throw new IllegalArgumentException("Divisão por zero não permitida");
                result = req.a() / req.b();
            }
            default -> throw new IllegalArgumentException("Operação inválida. Use +, -, * ou /");
        }
        return new CalcResponse(result);
    }
}