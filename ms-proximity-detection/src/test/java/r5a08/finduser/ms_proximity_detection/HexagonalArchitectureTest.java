package r5a08.finduser.ms_proximity_detection;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

class HexagonalArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("r5a08.finduser.ms_proximity_detection");

    @Test
    void le_domaine_ne_depend_d_aucun_framework_ni_adaptateur() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "org.apache.kafka..",
                        "com.fasterxml.jackson..", "tools.jackson..",
                        "..adapters..", "..config..")
                .check(classes);
    }

    @Test
    void les_adaptateurs_entrants_n_utilisent_pas_les_sortants() {
        noClasses().that().resideInAPackage("..adapters.in..")
                .should().dependOnClassesThat().resideInAPackage("..adapters.out..")
                .check(classes);
    }

    @Test
    void les_ports_sont_des_interfaces() {
        classes().that().resideInAPackage("..domain.port..")
                .should().beInterfaces()
                .check(classes);
    }
}
