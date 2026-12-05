package service;

import ui.StatsUI;
import java.util.*;

/**
 * BadgeManager.java — Estándar Oficial de Gamificación v6.2 (Total 90 Insignias)
 * Ubicación en proyecto: src/service/BadgeManager.java
 */
public class BadgeManager {

    public enum GenderProfile {
        MASCULINO,
        FEMENINO,
        NEUTRO
    }

    public static class ModuleProgress {
        private final String moduleCode;
        private int timesExposed;
        private double maturityScore;
        private int currentLevel;
        private final Set<Integer> unlockedBadges = new HashSet<>();

        public ModuleProgress(String moduleCode) {
            this.moduleCode = moduleCode;
            this.timesExposed = 0;
            this.maturityScore = 0.0;
            this.currentLevel = 0;
        }

        public String getModuleCode() { return moduleCode; }
        public int getTimesExposed() { return timesExposed; }
        public double getMaturityScore() { return maturityScore; }
        public int getCurrentLevel() { return currentLevel; }
        public Set<Integer> getUnlockedBadges() { return Collections.unmodifiableSet(unlockedBadges); }

        public void unlockBadge(int level) {
            if (level >= 1 && level <= 7) {
                unlockedBadges.add(level);
            }
        }

        public void updateScore(int timesExposed, double maturityScore) {
            this.timesExposed = timesExposed;
            this.maturityScore = maturityScore;
            int newLevel = calculateLevel(timesExposed, maturityScore);
            
            if (newLevel > this.currentLevel) {
                if (newLevel == 7) {
                    for (int l = 1; l <= 7; l++) {
                        unlockBadge(l);
                    }
                } else {
                    unlockBadge(newLevel);
                }
                this.currentLevel = newLevel;
            } else if (newLevel < this.currentLevel && newLevel > 0) {
                this.currentLevel = newLevel;
            }
        }
    }

    public static int calculateLevel(int timesExposed, double puntuacionMadurez) {
        if (timesExposed <= 0) {
            return 0;
        }
        if (Double.isNaN(puntuacionMadurez) || puntuacionMadurez < 0.0 || puntuacionMadurez > 10.0) {
            return 0;
        }

        if (Math.abs(puntuacionMadurez - 10.0) < 0.00001) {
            return 7;
        }

        if (puntuacionMadurez <= 1.0) return 1;
        if (puntuacionMadurez <= 3.5) return 2;
        if (puntuacionMadurez <= 5.5) return 3;
        if (puntuacionMadurez <= 7.5) return 4;
        if (puntuacionMadurez <= 9.0) return 5;
        if (puntuacionMadurez < 10.0) return 6;

        return 7;
    }

    private static final Map<String, Map<Integer, Map<GenderProfile, String>>> BADGE_CATALOG = new HashMap<>();

    static {
        initCatalog();
    }

    private static void initCatalog() {
        addBadge("PR", 1, "Estudiante — Invocador de Algoritmos Frustrado", "Estudiante — Invocadora de Algoritmos Frustrada", "Estudiante — Invocación de Algoritmos Frustrada");
        addBadge("PR", 2, "Becario en Prácticas — Luchador contra el NullPointer", "Becaria en Prácticas — Luchadora contra el NullPointer", "Personal en Prácticas — Batalla contra el NullPointer");
        addBadge("PR", 3, "Desarrollador Junior — Tejedor de Bucles", "Desarrolladora Junior — Tejedora de Bucles", "Dev Junior — Dominio de Bucles");
        addBadge("PR", 4, "Desarrollador Mid — Dominador de Objetos", "Desarrolladora Mid — Dominadora de Objetos", "Dev Mid — Control de Objetos");
        addBadge("PR", 5, "Desarrollador Senior — Maestro de Sintaxis", "Desarrolladora Senior — Maestra de Sintaxis", "Dev Senior — Maestría de Sintaxis");
        addBadge("PR", 6, "Ingeniero del Software — Guardián del Código", "Ingeniera del Software — Guardiana del Código", "Especialista del Software — Custodia del Código");
        addBadge("PR", 7, "Arquitecto del Software — Gran Oráculo Binario", "Arquitecta del Software — Gran Oráculo Binario", "Arquitectura del Software — Gran Oráculo Binario");

        addBadge("BD", 1, "Estudiante — Borrador Accidental de Tablas", "Estudiante — Borradora Accidental de Tablas", "Estudiante — Borrado Accidental de Tablas");
        addBadge("BD", 2, "Becario en Prácticas — Atrapado en un Cartesian Join", "Becaria en Prácticas — Atrapada en un Cartesian Join", "Personal en Prácticas — Bucle en Cartesian Join");
        addBadge("BD", 3, "Desarrollador Junior — Modelador Relacional", "Desarrolladora Junior — Modeladora Relacional", "Dev Junior — Modelado Relacional");
        addBadge("BD", 4, "Desarrollador Mid — Especialista en Consultas", "Desarrolladora Mid — Especialista en Consultas", "Dev Mid — Optimización de Consultas");
        addBadge("BD", 5, "Desarrollador Senior — Maestro de Claves", "Desarrolladora Senior — Maestra de Claves", "Dev Senior — Gobierno de Claves");
        addBadge("BD", 6, "Ingeniero de Datos — Custodio de Transacciones", "Ingeniera de Datos — Custodia de Transacciones", "Especialista de Datos — Control de Transacciones");
        addBadge("BD", 7, "Arquitecto de Datos — Dios de la Persistencia", "Arquitecta de Datos — Diosa de la Persistencia", "Arquitectura de Datos — Deidad de la Persistencia");

        addBadge("SI", 1, "Estudiante — Aterrorizado por la Terminal Root", "Estudiante — Aterrorizada por la Terminal Root", "Estudiante — Pánico en Terminal Root");
        addBadge("SI", 2, "Becario en Prácticas — Desconectador del Cable Principal", "Becaria en Prácticas — Desconectadora del Cable Principal", "Personal en Prácticas — Fallo de Cableado Principal");
        addBadge("SI", 3, "Desarrollador Junior — Enrutador de Redes", "Desarrolladora Junior — Enrutadora de Redes", "Dev Junior — Enrutamiento de Redes");
        addBadge("SI", 4, "Desarrollador Mid — Administrador de Procesos", "Desarrolladora Mid — Administradora de Procesos", "Dev Mid — Gobierno de Procesos");
        addBadge("SI", 5, "Desarrollador Senior — Maestro de Servidores", "Desarrolladora Senior — Maestra de Servidores", "Dev Senior — Control de Servidores");
        addBadge("SI", 6, "Ingeniero de Sistemas — Dominador de Puertos", "Ingeniera de Sistemas — Dominadora de Puertos", "Especialista de Sistemas — Dominio de Puertos");
        addBadge("SI", 7, "Arquitecto de Sistemas — Señor de la Red", "Arquitecta de Sistemas — Señora de la Red", "Arquitectura de Sistemas — Custodio de la Red");

        addBadge("ED", 1, "Estudiante — Víctima del Merge Conflict", "Estudiante — Víctima del Merge Conflict", "Estudiante — Caos en Merge Conflict");
        addBadge("ED", 2, "Becario en Prácticas — Lector de Logs Incomprensibles", "Becaria en Prácticas — Lectora de Logs Incomprensibles", "Personal en Prácticas — Detección de Logs");
        addBadge("ED", 3, "Desarrollador Junior — Constructor de Workflow", "Desarrolladora Junior — Constructora de Workflow", "Dev Junior — Diseño de Workflow");
        addBadge("ED", 4, "Desarrollador Mid — Especialista en Depuración", "Desarrolladora Mid — Especialista en Depuración", "Dev Mid — Depuración Avanzada");
        addBadge("ED", 5, "Desarrollador Senior — Maestro del CI/CD", "Desarrolladora Senior — Maestra del CI/CD", "Dev Senior — Automatización CI/CD");
        addBadge("ED", 6, "Ingeniero de Integración — Dominador de Compilación", "Ingeniera de Integración — Dominadora de Compilación", "Especialista de Integración — Control de Compilación");
        addBadge("ED", 7, "Arquitecto de Workflow — Imperator del Entorno", "Arquitecta de Workflow — Imperatriz del Entorno", "Arquitectura de Workflow — Imperium del Entorno");

        addBadge("LM", 1, "Estudiante — Olvidador del Cierre de Etiqueta", "Estudiante — Olvidadora del Cierre de Etiqueta", "Estudiante — Error de Cierre de Etiqueta");
        addBadge("LM", 2, "Becario en Prácticas — Desesperado con el CSS Flexbox", "Becaria en Prácticas — Desesperada con el CSS Flexbox", "Personal en Prácticas — Conflicto con CSS Flexbox");
        addBadge("LM", 3, "Desarrollador Junior — Diseñador de Hojas CSS", "Desarrolladora Junior — Diseñadora de Hojas CSS", "Dev Junior — Maquetación CSS");
        addBadge("LM", 4, "Desarrollador Mid — Estructurador del DOM", "Desarrolladora Mid — Estructuradora del DOM", "Dev Mid — Estructura del DOM");
        addBadge("LM", 5, "Desarrollador Senior — Maestro del Estilado", "Desarrolladora Senior — Maestra del Estilado", "Dev Senior — Diseño Semántico");
        addBadge("LM", 6, "Ingeniero de Marcado — Modelador de Esquemas", "Ingeniera de Marcado — Modeladora de Esquemas", "Especialista de Marcado — Esquemas XML");
        addBadge("LM", 7, "Arquitecto de Esquemas — Metatrón de Metadatos", "Arquitecta de Esquemas — Metatrón de Metadatos", "Arquitectura de Esquemas — Metatrón de Metadatos");

        addBadge("IPE_1", 1, "Estudiante — Abrumado por la Jerga Laboral", "Estudiante — Abrumada por la Jerga Laboral", "Estudiante — Bloqueo en Jerga Laboral");
        addBadge("IPE_1", 2, "Becario en Prácticas — Coleccionista de Rechazos", "Becaria en Prácticas — Coleccionista de Rechazos", "Personal en Prácticas — Proceso Selección Inicial");
        addBadge("IPE_1", 3, "Consultor Junior — Analista de Convenios", "Consultora Junior — Analista de Convenios", "Consultoría Junior — Análisis de Convenios");
        addBadge("IPE_1", 4, "Consultor Mid — Estratega de Carrera", "Consultora Mid — Estratega de Carrera", "Consultoría Mid — Estrategia de Carrera");
        addBadge("IPE_1", 5, "Consultor Senior — Referente Laboral", "Consultora Senior — Referente Laboral", "Consultoría Senior — Referente Laboral");
        addBadge("IPE_1", 6, "Ingeniero de Carrera — Negociador Táctico", "Ingeniera de Carrera — Negociadora Táctica", "Especialista de Carrera — Negociación Táctica");
        addBadge("IPE_1", 7, "Arquitecto de Estrategia — Titán de la Estrategia", "Arquitecta de Estrategia — Titánide de la Estrategia", "Arquitectura de Estrategia — Titán de la Estrategia");

        addBadge("ING", 1, "Estudiante — Traductante Literal de Google", "Estudiante — Traductante Literal de Google", "Estudiante — Traducción Literal");
        addBadge("ING", 2, "Becario en Prácticas — Mudo en la Daily Standup", "Becaria en Prácticas — Muda en la Daily Standup", "Personal en Prácticas — Silencio en Daily Standup");
        addBadge("ING", 3, "Comunicador Junior — Redactor Técnico", "Comunicadora Junior — Redactora Técnica", "Comunicación Junior — Redacción Técnica");
        addBadge("ING", 4, "Comunicador Mid — Especialista Multilingüe", "Comunicadora Mid — Especialista Multilingüe", "Comunicación Mid — Especialidad Multilingüe");
        addBadge("ING", 5, "Comunicador Senior — Embajador Técnico", "Comunicadora Senior — Embajador Técnico", "Comunicación Senior — Representividad Técnica");
        addBadge("ING", 6, "Ingeniero Multilingüe — Fluidez Global", "Ingeniera Multilingüe — Fluidez Global", "Especialista Multilingüe — Fluidez Global");
        addBadge("ING", 7, "Arquitecto de Comunicación — Oráculo Bilingüe", "Arquitecta de Comunicación — Oráculo Bilingüe", "Arquitectura de Comunicación — Oráculo Bilingüe");

        addBadge("AD", 1, "Estudiante — Paralizado por el Mapeo ORM", "Estudiante — Paralizada por el Mapeo ORM", "Estudiante — Bloqueo en Mapeo ORM");
        addBadge("AD", 2, "Becario en Prácticas — Generador de Queries Lentas", "Becaria en Prácticas — Generadora de Queries Lentas", "Personal en Prácticas — Latencia en Queries");
        addBadge("AD", 3, "Desarrollador Junior — Navegante ORM", "Desarrolladora Junior — Navegante ORM", "Dev Junior — Navegación ORM");
        addBadge("AD", 4, "Desarrollador Mid — Mapeador de Entidades", "Desarrolladora Mid — Mapeadora de Entidades", "Dev Mid — Mapeo de Entidades");
        addBadge("AD", 5, "Desarrollador Senior — Especialista Hibernate", "Desarrolladora Senior — Especialista Hibernate", "Dev Senior — Dominio Hibernate");
        addBadge("AD", 6, "Ingeniero de Persistencia — Custodio de Flujos", "Ingeniera de Persistencia — Custodia de Flujos", "Especialista de Persistencia — Control de Flujos");
        addBadge("AD", 7, "Arquitecto del Flujo de Datos — Soberano del Flujo", "Arquitecta del Flujo de Datos — Soberana del Flujo", "Arquitectura del Flujo de Datos — Soberanía del Flujo");

        addBadge("DI", 1, "Estudiante — Diseñador del Botón Invisible", "Estudiante — Diseñadora del Botón Invisible", "Estudiante — Diseño de Botón Invisible");
        addBadge("DI", 2, "Becario en Prácticas — Destructor de Paletas", "Becaria en Prácticas — Destructora de Paletas", "Personal en Prácticas — Conflicto de Paletas");
        addBadge("DI", 3, "Diseñador Junior UI — Constructor de Estilos", "Diseñadora Junior UI — Constructora de Estilos", "Diseño Junior UI — Construcción de Estilos");
        addBadge("DI", 4, "Diseñador Mid UX — Especialista Responsive", "Diseñadora Mid UX — Especialista Responsive", "Diseño Mid UX — Especialidad Responsive");
        addBadge("DI", 5, "Diseñador Senior UI/UX — Maestro de Experiencias", "Diseñadora Senior UI/UX — Maestra de Experiencias", "Diseño Senior UI/UX — Maestría de Experiencias");
        addBadge("DI", 6, "Ingeniero de Interfaces — Armonizador del Píxel", "Ingeniera de Interfaces — Armonizadora del Píxel", "Especialista de Interfaces — Armonía del Píxel");
        addBadge("DI", 7, "Arquitecto de Experiencias — Dios de la Interfaz", "Arquitecta de Experiencias — Diosa de la Interfaz", "Arquitectura de Experiencias — Alquimista de la Interfaz");

        addBadge("PMDM", 1, "Estudiante — Atrapado en el Emulador Colgado", "Estudiante — Atrapada en el Emulador Colgado", "Estudiante — Bloqueo en Emulador");
        addBadge("PMDM", 2, "Becario en Prácticas — Generador de APKs Corruptos", "Becaria en Prácticas — Generadora de APKs Corruptos", "Personal en Prácticas — Fallo en Compilación APK");
        addBadge("PMDM", 3, "Desarrollador Junior Android — Operador de Sensores", "Desarrolladora Junior Android — Operadora de Sensores", "Dev Junior Android — Operación de Sensores");
        addBadge("PMDM", 4, "Desarrollador Mid Mobile — Alquimista Multimedia", "Desarrolladora Mid Mobile — Alquimista Multimedia", "Dev Mid Mobile — Alquimia Multimedia");
        addBadge("PMDM", 5, "Desarrollador Senior Mobile — Especialista Multiplataforma", "Desarrolladora Senior Mobile — Especialista Multiplataforma", "Dev Senior Mobile — Dominio Multiplataforma");
        addBadge("PMDM", 6, "Ingeniero Android — Maestro de APKs", "Ingeniera Android — Maestra de APKs", "Especialista Android — Control de APKs");
        addBadge("PMDM", 7, "Arquitecto Multiplataforma — Imperator Multiplataforma", "Arquitecta Multiplataforma — Imperatriz Multiplataforma", "Arquitectura Multiplataforma — Dominio Multiplataforma");

        addBadge("SGE", 1, "Estudiante — Desorientado en el Cuadro ERP", "Estudiante — Desorientada en el Cuadro ERP", "Estudiante — Desorientación en Cuadro ERP");
        addBadge("SGE", 2, "Becario en Prácticas — Rompedor del Inventario", "Becaria en Prácticas — Rompedora del Inventario", "Personal en Prácticas — Incidencia en Inventario");
        addBadge("SGE", 3, "Consultor Junior ERP — Integrador de Módulos", "Consultora Junior ERP — Integradora de Módulos", "Consultoría Junior ERP — Integración de Módulos");
        addBadge("SGE", 4, "Consultor Mid ERP — Arquitecto de Procesos", "Consultora Mid ERP — Arquitecta de Procesos", "Consultoría Mid ERP — Diseño de Procesos");
        addBadge("SGE", 5, "Consultor Senior ERP — Magnate Digital", "Consultora Senior ERP — Magnate Digital", "Consultoría Senior ERP — Dirección Digital");
        addBadge("SGE", 6, "Ingeniero de Procesos ERP — Director de Datos", "Ingeniera de Procesos ERP — Directora de Datos", "Especialista de Procesos ERP — Gobierno de Datos");
        addBadge("SGE", 7, "Arquitecto Empresarial — Corporation Imperator", "Arquitecta Empresarial — Corporation Imperatriz", "Arquitectura Empresarial — Corporation Imperium");

        addBadge("IPE_2", 1, "Estudiante — Aterrorizado por la Prueba Técnica", "Estudiante — Aterrorizada por la Prueba Técnica", "Estudiante — Pánico en Prueba Técnica");
        addBadge("IPE_2", 2, "Becario en Prácticas — Víctima del Síndrome del Impostor", "Becaria en Prácticas — Víctima del Síndrome del Impostor", "Personal en Prácticas — Choque del Impostor");
        addBadge("IPE_2", 3, "Gestor Junior — Profesional Emergente", "Gestora Junior — Profesional Emergente", "Gestión Junior — Perfil Emergente");
        addBadge("IPE_2", 4, "Gestor Mid — Líder de Equipos", "Gestora Mid — Líder de Equipos", "Gestión Mid — Liderazgo de Equipos");
        addBadge("IPE_2", 5, "Gestor Senior — Magno Estratega", "Gestora Senior — Magna Estratega", "Gestión Senior — Alta Estrategia");
        addBadge("IPE_2", 6, "Ingeniero de Proyectos — Planificador de Éxito", "Ingeniera de Proyectos — Planificadora de Éxito", "Especialista de Proyectos — Planificación de Éxito");
        addBadge("IPE_2", 7, "Arquitecto de Futuro — Forjador de Destinos", "Arquitecta de Futuro — Forjadora de Destinos", "Arquitectura de Futuro — Forja de Destinos");

        addBadge("PROY", 1, "Estudiante — Desbordado por el Scope", "Estudiante — Desbordada por el Scope", "Estudiante — Bloqueo de Scope");
        addBadge("PROY", 2, "Becario en Prácticas — Ensamblador de Código Spaguetti", "Becaria en Prácticas — Ensambladora de Código Spaguetti", "Personal en Prácticas — Conflicto de Código Spaguetti");
        addBadge("PROY", 3, "Desarrollador Junior — Ensamblador de Sistemas", "Desarrolladora Junior — Ensambladora de Sistemas", "Dev Junior — Ensamblado de Sistemas");
        addBadge("PROY", 4, "Desarrollador Mid — Director de Producto", "Desarrolladora Mid — Directora de Producto", "Dev Mid — Dirección de Producto");
        addBadge("PROY", 5, "Desarrollador Senior — Sintetizador del Ciclo", "Desarrolladora Senior — Sintetizadora del Ciclo", "Dev Senior — Síntesis del Ciclo");
        addBadge("PROY", 6, "Ingeniero de Integración Global — Maestre de Sistemas", "Ingeniera de Integración Global — Maestra de Sistemas", "Especialista de Integración — Maestría de Sistemas");
        addBadge("PROY", 7, "Arquitecto del Sistema Global — Leyenda de la Integración", "Arquitecta del Sistema Global — Leyenda de la Integración", "Arquitectura del Sistema Global — Leyenda de la Integración");
    }

    private static void addBadge(String moduleCode, int level, String masc, String fem, String neutro) {
        BADGE_CATALOG.putIfAbsent(moduleCode, new HashMap<>());
        Map<GenderProfile, String> genderMap = new EnumMap<>(GenderProfile.class);
        genderMap.put(GenderProfile.MASCULINO, masc);
        genderMap.put(GenderProfile.FEMENINO, fem);
        genderMap.put(GenderProfile.NEUTRO, neutro);
        BADGE_CATALOG.get(moduleCode).put(level, genderMap);
    }

    public static String getBadgeTitle(String moduleCode, int level, GenderProfile profile) {
        if (level == 0) {
            return "Inexplorado";
        }
        Map<Integer, Map<GenderProfile, String>> moduleBadges = BADGE_CATALOG.get(moduleCode);
        if (moduleBadges != null && moduleBadges.containsKey(level)) {
            Map<GenderProfile, String> genderMap = moduleBadges.get(level);
            if (genderMap != null && genderMap.containsKey(profile)) {
                return genderMap.get(profile);
            }
        }
        return "Insignia Nivel " + level;
    }

    public static String getGlobalSiliconTitle(GenderProfile profile) {
        switch (profile) {
            case MASCULINO: return "DIOS DEL SILICIO";
            case FEMENINO: return "DIOSA DEL SILICIO";
            case NEUTRO: default: return "DEIDAD DEL SILICIO";
        }
    }

    public static String formatConsoleBadgeString(ModuleProgress progress, GenderProfile profile) {
        int lvl = progress.getCurrentLevel();
        String code = progress.getModuleCode();
        String fullName = StatsUI.getModuleName(code);
        if (lvl == 0) {
            return String.format("  %-26s Nivel 0 — Inexplorado", fullName);
        }
        String badgeTitle = getBadgeTitle(code, lvl, profile);
        String prefixIcon = (lvl == 7) ? "👑" : (lvl >= 5) ? "⚡" : "👍";
        return String.format("  %-26s %s Nivel %d: %s (Nota: %.2f)", 
                fullName, prefixIcon, lvl, badgeTitle, progress.getMaturityScore());
    }
}
