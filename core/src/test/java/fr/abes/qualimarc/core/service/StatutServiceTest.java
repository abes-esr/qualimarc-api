package fr.abes.qualimarc.core.service;

import fr.abes.qualimarc.core.repository.basexml.NoticesBibioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {StatutsService.class})
public class StatutServiceTest {
    @Autowired
    StatutsService service;

    @MockitoBean
    NoticesBibioRepository noticeRepository;

    @MockitoBean
    @Qualifier("baseXmlJdbcTemplate")
    private JdbcTemplate baseXmlJdbcTemplate;

    @MockitoBean
    @Qualifier("qualimarcJdbcTemplate")
    private JdbcTemplate qualimarcJdbcTemplate;

    @Test
    void testGetStatutBaseXmlOk() {
        Mockito.when(baseXmlJdbcTemplate.queryForObject("SELECT SYSDATE FROM DUAL", String.class)).thenReturn("Test");
        Assertions.assertTrue(service.getStatutBaseXml());
    }

    @Test
    void testGetStatutBaseXmlError() {
        Mockito.doThrow(CannotGetJdbcConnectionException.class).when(baseXmlJdbcTemplate).queryForObject("SELECT SYSDATE FROM DUAL", String.class);
        Assertions.assertFalse(service.getStatutBaseXml());
    }

    @Test
    void testGetStatutBaseQualimarcOk() {
        Mockito.when(qualimarcJdbcTemplate.queryForObject("SELECT 1", String.class)).thenReturn("Test");
        Assertions.assertTrue(service.getStatutBaseQualimarc());
    }

    @Test
    void testGetStatutBaseQualimarcError() {
        Mockito.doThrow(CannotGetJdbcConnectionException.class).when(qualimarcJdbcTemplate).queryForObject("SELECT SYSDATE FROM DUAL", String.class);
        Assertions.assertFalse(service.getStatutBaseQualimarc());
    }

    @Test
    void testGetDateLastPpnSynchronised() {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        Calendar now = Calendar.getInstance();
        Mockito.when(noticeRepository.findLastDateEtatBefore(Mockito.any())).thenReturn(Optional.of(now));

        Assertions.assertEquals(format.format(now.getTime()), service.getDateLastPpnSynchronised());
    }

    @Test
    void testGetDateLastPpnSynchronisedEmpty() {
        Mockito.when(noticeRepository.findLastDateEtatBefore(Mockito.any())).thenReturn(Optional.empty());
        Assertions.assertEquals("Impossible de récupérer le dernier PPN connnu", service.getDateLastPpnSynchronised());
    }

    @Test
    void testGetDateLastPpnSynchronisedError() {
        Mockito.doThrow(CannotGetJdbcConnectionException.class).when(noticeRepository).findLastDateEtatBefore(Mockito.any());
        Assertions.assertEquals("Impossible de récupérer le dernier PPN connnu", service.getDateLastPpnSynchronised());
    }
}
