package pe.edu.inventech.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.model.Movimiento;
import pe.edu.inventech.model.TipoMovimiento;
import pe.edu.inventech.repository.MovimientoRepository;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KardexServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @InjectMocks
    private KardexService kardexService;

    @Test
    void buscar_ConFiltros_RetornaPagina() {

        TipoMovimiento tipo = TipoMovimiento.values()[0];
        LocalDate desde = LocalDate.of(2026, 1, 1);
        LocalDate hasta = LocalDate.of(2026, 1, 31);

        when(movimientoRepository.kardex(
                eq(1), eq(2), eq(tipo),
                eq(desde.atStartOfDay()),
                eq(hasta.plusDays(1).atStartOfDay()),
                any(Pageable.class)
        )).thenAnswer(invocation ->
                Page.empty(invocation.getArgument(5))
        );

        PaginaResponse<?> resultado = kardexService.buscar(
                1, 2, tipo.name(), desde, hasta, 0, 10
        );

        assertNotNull(resultado);
        assertEquals(0, resultado.pagina());
        assertEquals(10, resultado.tamanio());
        assertEquals(0, resultado.totalElementos());

        verify(movimientoRepository).kardex(
                eq(1), eq(2), eq(tipo),
                eq(desde.atStartOfDay()),
                eq(hasta.plusDays(1).atStartOfDay()),
                any(Pageable.class)
        );
    }

    @Test
    void buscar_SinFiltros_RetornaPaginaVacia() {

        when(movimientoRepository.kardex(
                isNull(), isNull(), isNull(),
                isNull(), isNull(), any(Pageable.class)
        )).thenAnswer(invocation ->
                Page.empty(invocation.getArgument(5))
        );

        PaginaResponse<?> resultado = kardexService.buscar(
                null, null, null, null, null, 0, 10
        );

        assertNotNull(resultado);
        assertTrue(resultado.contenido().isEmpty());

        verify(movimientoRepository).kardex(
                isNull(), isNull(), isNull(),
                isNull(), isNull(), any(Pageable.class)
        );
    }

    @Test
    void buscar_TipoInvalido_LanzaExcepcion() {

        assertThrows(
                RuntimeException.class,
                () -> kardexService.buscar(
                        1, 1, "TIPO_INEXISTENTE",
                        null, null, 0, 10
                )
        );

        verifyNoInteractions(movimientoRepository);
    }
}
