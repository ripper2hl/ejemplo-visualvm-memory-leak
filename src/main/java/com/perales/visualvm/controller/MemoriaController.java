package com.perales.visualvm.controller;

import com.perales.visualvm.model.ObjetoEnMemoria;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class MemoriaController {

    // Lista estática: el Garbage Collector NUNCA podrá borrar los objetos que metamos aquí
    private static final List<ObjetoEnMemoria> LISTA_CON_LEAK = new ArrayList<>();

    @GetMapping("/sano")
    public String consumoSano() {
        List<ObjetoEnMemoria> listaTemporal = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            listaTemporal.add(new ObjetoEnMemoria(i, "Objeto temporal " + i));
        }
        // Al terminar el método, listaTemporal pierde su referencia y el GC limpia los 50 objetos
        return "Se crearon 50 instancias temporales de ObjetoEnMemoria (con serrucho)";
    }

    @GetMapping("/leak")
    public String provocarLeak() {
        int inicio = LISTA_CON_LEAK.size();
        for (int i = 0; i < 20; i++) {
            LISTA_CON_LEAK.add(new ObjetoEnMemoria(inicio + i, "Objeto retenido " + (inicio + i)));
        }
        return "Instancias de ObjetoEnMemoria acumuladas en memoria: " + LISTA_CON_LEAK.size();
    }
}
