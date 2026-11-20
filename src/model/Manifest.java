package model;

import java.util.ArrayList;
import java.util.List;

public class Manifest {
    private List<ModuleInfo> modules;

    public Manifest() {
        this.modules = new ArrayList<>();
    }

    public Manifest(List<ModuleInfo> modules) {
        this.modules = modules;
    }

    public List<ModuleInfo> getModules() {
        return modules;
    }

    public void setModules(List<ModuleInfo> modules) {
        this.modules = modules;
    }

    // Catálogo oficial estático para calcular las Diana Radiales
    public static List<ModuleInfo> getOfficialCatalog() {
        List<ModuleInfo> catalog = new ArrayList<>();
        catalog.add(new ModuleInfo("SI", "Sistemas Informáticos", null));
        catalog.add(new ModuleInfo("ED", "Entornos de Desarrollo", null));
        catalog.add(new ModuleInfo("BD", "Bases de Datos", null));
        catalog.add(new ModuleInfo("PR", "Programación", null));
        catalog.add(new ModuleInfo("LM", "Lenguajes de Marcas", null));
        catalog.add(new ModuleInfo("IPE", "Itinerario Empleabilidad I", null));
        catalog.add(new ModuleInfo("ING", "Inglés Técnico", null));

        catalog.add(new ModuleInfo("AD", "Acceso a Datos", null));
        catalog.add(new ModuleInfo("DI", "Desarrollo de Interfaces", null));
        catalog.add(new ModuleInfo("PMDM", "Prog. Multimedia y Disp. Móviles", null));
        catalog.add(new ModuleInfo("SGE", "Sistemas de Gestión Empresarial", null));
        catalog.add(new ModuleInfo("IPE2", "Itinerario Empleabilidad II", null));
        catalog.add(new ModuleInfo("PROY", "Proyecto Intermodular", null));

        return catalog;
    }
}