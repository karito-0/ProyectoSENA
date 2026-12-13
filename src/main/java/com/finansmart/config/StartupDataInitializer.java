package com.finansmart.config;

import com.finansmart.entity.Categoria;
import com.finansmart.entity.Consejo;
import com.finansmart.entity.Rol;
import com.finansmart.repository.CategoriaRepository;
import com.finansmart.repository.ConsejoRepository;
import com.finansmart.repository.RolRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StartupDataInitializer implements ApplicationRunner {
    private final RolRepository roles;
    private final CategoriaRepository categories;
    private final ConsejoRepository advice;

    public StartupDataInitializer(RolRepository roles, CategoriaRepository categories, ConsejoRepository advice) {
        this.roles = roles;
        this.categories = categories;
        this.advice = advice;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (roles.count() == 0) {
            roles.saveAll(List.of(role("usuario"), role("administrador")));
        }
        if (categories.count() == 0) {
            categories.saveAll(List.of(
                category("Salario", "INGRESO", "#27904F"), category("Ventas", "INGRESO", "#15569B"),
                category("Alimentación", "GASTO", "#D97706"), category("Vivienda", "GASTO", "#0B3A6B"),
                category("Transporte", "GASTO", "#BE2B2B"), category("Salud", "GASTO", "#27904F"),
                category("Educación", "GASTO", "#15569B"), category("Otros", "GASTO", "#61728A")
            ));
        }
        if (advice.count() == 0) {
            LocalDate today = LocalDate.now();
            advice.saveAll(List.of(
                advice("Registra cada gasto", "Anota tus gastos el mismo día para reconocer patrones de consumo.", "presupuesto", today),
                advice("Ahorra primero", "Programa un aporte a tus metas al recibir ingresos.", "ahorro", today),
                advice("Compara opciones", "Antes de adquirir un producto financiero, compara costos y condiciones.", "decisiones", today)
            ));
        }
    }

    private Rol role(String name) { Rol row = new Rol(); row.setNombre(name); row.setActivo(true); return row; }
    private Categoria category(String name, String type, String color) { Categoria row = new Categoria(); row.setNombre(name); row.setTipoMovimiento(type); row.setColor(color); row.setActiva(true); return row; }
    private Consejo advice(String title, String content, String topic, LocalDate since) { Consejo row = new Consejo(); row.setTitulo(title); row.setContenido(content); row.setTema(topic); row.setVigenciaDesde(since); row.setEstadoPublicacion("PUBLICADO"); return row; }
}
