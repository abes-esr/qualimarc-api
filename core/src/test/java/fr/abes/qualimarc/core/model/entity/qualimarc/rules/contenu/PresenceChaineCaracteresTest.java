package fr.abes.qualimarc.core.model.entity.qualimarc.rules.contenu;

import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import fr.abes.qualimarc.core.model.entity.notice.NoticeXml;
import fr.abes.qualimarc.core.model.entity.qualimarc.rules.contenu.chainecaracteres.ChaineCaracteres;
import fr.abes.qualimarc.core.utils.BooleanOperateur;
import fr.abes.qualimarc.core.utils.TypeVerification;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.TreeSet;

@SpringBootTest(classes = {PresenceChaineCaracteres.class})
public class PresenceChaineCaracteresTest {

    @Value("classpath:143519379.xml")
    private Resource xmlFileNotice;

    private NoticeXml notice;

    @BeforeEach
    void init() throws IOException {
        String xml = IOUtils.toString(new FileInputStream(xmlFileNotice.getFile()), StandardCharsets.UTF_8);
        JacksonXmlModule module = new JacksonXmlModule();
        module.setDefaultUseWrapper(false);
        XmlMapper mapper = new XmlMapper(module);
        this.notice = mapper.readValue(xml, NoticeXml.class);
    }

    @Test
    @DisplayName("Zone absente")
    void isValid() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte imprimé", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(0, "999",false, "", TypeVerification.STRICTEMENT, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("Sous-zone absente")
    void isValid0() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte imprimé", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres0 = new PresenceChaineCaracteres(0, "200",false, "g", TypeVerification.STRICTEMENT, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres0.isValid(notice));
    }

    @Test
    @DisplayName("contient STRICTEMENT la chaine de caractères")
    void isValid1() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte imprimé", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres1 = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.STRICTEMENT, listChaineCaracteres);
        Assertions.assertTrue(presenceChaineCaracteres1.isValid(notice));
    }

    @Test
    @DisplayName("ne contient pas STRICTEMENT la chaine de caractères")
    void isValid2() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte imprime", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres1 = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.STRICTEMENT, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres1.isValid(notice));
    }

    @Test
    @DisplayName("contient STRICTEMENT une des chaines de caractères")
    void isValid3() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Texte", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "Texte imprimé", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.STRICTEMENT, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne contient pas STRICTEMENT une des chaines de caractères")
    void isValid4() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Texte", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "Texte imprime", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.STRICTEMENT, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("COMMENCE par la chaine de caractères")
    void isValid5() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.COMMENCE, listChaineCaracteres);
        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne COMMENCE pas par la chaine de caractères")
    void isValid6() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Convention", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.COMMENCE, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("COMMENCE par une des chaines de caractères")
    void isValid7() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "Texte", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false,"b", TypeVerification.COMMENCE, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne COMMENCE pas par une des chaines de caractères")
    void isValid8() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "[brochure", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.COMMENCE, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("TERMINE par la chaine de caractères")
    void isValid9() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "imprimé", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.TERMINE, listChaineCaracteres);
        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne TERMINE pas par la chaine de caractères")
    void isValid10() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "imprime", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.TERMINE, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("TERMINE par une des chaines de caractères")
    void isValid11() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "imprimé", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false,"b", TypeVerification.TERMINE, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne TERMINE pas par une des chaines de caractères")
    void isValid12() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "[brochure", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.TERMINE, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("CONTIENT la chaine de caractères")
    void isValid13() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "xte imp", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.CONTIENT, listChaineCaracteres);
        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne CONTIENT pas la chaine de caractères")
    void isValid14() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "xteimp", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.CONTIENT, listChaineCaracteres);
        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("CONTIENT une des chaines de caractères")
    void isValid15() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(2, BooleanOperateur.OU, "xte imp", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.CONTIENT, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("CONTIENT toutes les chaines de caractères")
    void isValid16() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Texte", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.ET, "xte imp", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.CONTIENT, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne CONTIENT pas les chaines de caractères")
    void isValid17() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, BooleanOperateur.OU, "Convention", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.OU, "[brochure", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.CONTIENT, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("La deuxième occurence de la zone contient STRICTEMENT la chaine de caractères")
    void isValid18() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Test des TU", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.OU, "Test", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        listChaineCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres1 = new PresenceChaineCaracteres(1, "990", false,"b", TypeVerification.STRICTEMENT, listChaineCaracteres);
        Assertions.assertTrue(presenceChaineCaracteres1.isValid(notice));
    }

    @Test
    @DisplayName("NECONTIENTPAS la chaine de caractères")
    void isValid19() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Convention", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.NECONTIENTPAS, listChaineCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne NECONTIENTPAS pas la chaine de caractères")
    void isValid20() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "Texte", null);
        TreeSet<ChaineCaracteres> listChaineCaracteres = new TreeSet<>();
        listChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.NECONTIENTPAS, listChaineCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("NECONTIENTPAS une des chaines de caractères")
    void isValid21() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Texte", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.OU, "Convention", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "990",false, "b", TypeVerification.NECONTIENTPAS, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne NECONTIENTPAS pas une des chaines de caractères")
    void isValid22() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "Texte", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.OU, "imprimé", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.NECONTIENTPAS, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("NECONTIENTPAS toutes les chaines de caractères")
    void isValid23() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1, "collective", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.ET, "Convention", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200", false,"b", TypeVerification.NECONTIENTPAS, listChainesCaracteres);

        Assertions.assertTrue(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("ne NECONTIENTPAS pas toutes les chaines de caractères")
    void isValid24() {
        ChaineCaracteres chaineCaracteres1 = new ChaineCaracteres(1,"imprimé", null);
        ChaineCaracteres chaineCaracteres2 = new ChaineCaracteres(1, BooleanOperateur.ET, "Texte", null);
        TreeSet<ChaineCaracteres> listChainesCaracteres = new TreeSet<>();
        listChainesCaracteres.add(chaineCaracteres1);
        listChainesCaracteres.add(chaineCaracteres2);
        PresenceChaineCaracteres presenceChaineCaracteres = new PresenceChaineCaracteres(1, "200",false, "b", TypeVerification.NECONTIENTPAS, listChainesCaracteres);

        Assertions.assertFalse(presenceChaineCaracteres.isValid(notice));
    }

    @Test
    @DisplayName("Controle d'une chaîne de caractère sur une plage de positions spécifiée")
    void isValid25() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "100",true, "a", 22, 24, TypeVerification.STRICTEMENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("Controle d'une chaîne de caractère sur une plage de positions spécifiée avec la mauvaise borne de fin")
    void isValid27() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "100",true, "a", 22, 29, TypeVerification.STRICTEMENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(rule.isValid(notice));
    }

    @Test
    @DisplayName("Controle d'une chaîne de caractère sur une position de début spécifiée, mais sans position de fin spécifiée")
    void isValid28() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "100",true, "a", 22, null, TypeVerification.CONTIENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("Controle d'une chaîne de caractère sur une position de fin spécifiée, mais sans position de début spécifiée")
    void isValid29() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "100",true, "a", null, 24, TypeVerification.CONTIENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("test détection de caractères vides dans une sous zone")
    void isValid30() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "[VIDE]", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "105",true, "a", TypeVerification.CONTIENT);
        rule.addChaineCaracteres(chaineCaracteres);

        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("test détection de trois premiers caractères vides dans une sous zone")
    void isValid31() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "[VIDE][VIDE][VIDE]", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "105",true, "a", 0, 2, TypeVerification.STRICTEMENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("test sur zone 110 de recherche d'un caractère vide à la position 7")
    void isValid32() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "[VIDE]", null);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(2, "110", true, "a", 7, 7, TypeVerification.STRICTEMENT);
        rule.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(rule.isValid(notice));
    }

    @Test
    @DisplayName("Controle de positions hors bornes : borne fin clampée à la longueur, start hors bornes retourne false")
    void isValidOutOfBoundsPositions() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres ruleEndTooLarge = new PresenceChaineCaracteres(1, "100", true, "a", 22, 999, TypeVerification.CONTIENT);
        ruleEndTooLarge.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(ruleEndTooLarge.isValid(notice));

        PresenceChaineCaracteres ruleStartAtLength = new PresenceChaineCaracteres(1, "100", true, "a", 36, null, TypeVerification.CONTIENT);
        ruleStartAtLength.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(ruleStartAtLength.isValid(notice));

        PresenceChaineCaracteres ruleStartTooLarge = new PresenceChaineCaracteres(1, "100", true, "a", 999, null, TypeVerification.CONTIENT);
        ruleStartTooLarge.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(ruleStartTooLarge.isValid(notice));

        PresenceChaineCaracteres ruleNegativeStart = new PresenceChaineCaracteres(1, "100", true, "a", -1, 5, TypeVerification.CONTIENT);
        ruleNegativeStart.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(ruleNegativeStart.isValid(notice));

        PresenceChaineCaracteres ruleStartAtLengthNotContains = new PresenceChaineCaracteres(1, "100", true, "a", 36, null, TypeVerification.NECONTIENTPAS);
        ruleStartAtLengthNotContains.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(ruleStartAtLengthNotContains.isValid(notice));

        PresenceChaineCaracteres ruleStartTooLargeNotContains = new PresenceChaineCaracteres(1, "100", true, "a", 999, null, TypeVerification.NECONTIENTPAS);
        ruleStartTooLargeNotContains.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(ruleStartTooLargeNotContains.isValid(notice));

        PresenceChaineCaracteres ruleNegativeStartNotContains = new PresenceChaineCaracteres(1, "100", true, "a", -1, 5, TypeVerification.NECONTIENTPAS);
        ruleNegativeStartNotContains.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(ruleNegativeStartNotContains.isValid(notice));
    }

    @Test
    @DisplayName("Sous-zone à valeur null sans positions : NECONTIENTPAS évalue sur chaîne vide")
    void isValidNullValueWithoutPositions() {
        NoticeXml noticeWithNull = new NoticeXml();
        fr.abes.qualimarc.core.model.entity.notice.Datafield df = new fr.abes.qualimarc.core.model.entity.notice.Datafield();
        df.setTag("100");
        fr.abes.qualimarc.core.model.entity.notice.SubField sf = new fr.abes.qualimarc.core.model.entity.notice.SubField();
        sf.setCode("a");
        sf.setValue(null);
        df.setSubFields(java.util.List.of(sf));
        noticeWithNull.setDatafields(java.util.List.of(df));

        ChaineCaracteres chaineCaracteres = new ChaineCaracteres(1, "fre", null);
        PresenceChaineCaracteres ruleNotContains = new PresenceChaineCaracteres(1, "100", true, "a", null, null, TypeVerification.NECONTIENTPAS);
        ruleNotContains.addChaineCaracteres(chaineCaracteres);
        Assertions.assertTrue(ruleNotContains.isValid(noticeWithNull));

        PresenceChaineCaracteres ruleContains = new PresenceChaineCaracteres(1, "100", true, "a", null, null, TypeVerification.CONTIENT);
        ruleContains.addChaineCaracteres(chaineCaracteres);
        Assertions.assertFalse(ruleContains.isValid(noticeWithNull));
    }

    @Test
    @DisplayName("test getZones")
    void getZones() {
        ChaineCaracteres chaineCaracteres = new ChaineCaracteres();
        TreeSet<ChaineCaracteres> list1ChaineCaracteres = new TreeSet<>();
        list1ChaineCaracteres.add(chaineCaracteres);
        PresenceChaineCaracteres rule = new PresenceChaineCaracteres(1, "020", false,"a", TypeVerification.STRICTEMENT, list1ChaineCaracteres);

        Assertions.assertEquals(1, rule.getZones().size());
        Assertions.assertEquals("020$a", rule.getZones().get(0));
    }
}
