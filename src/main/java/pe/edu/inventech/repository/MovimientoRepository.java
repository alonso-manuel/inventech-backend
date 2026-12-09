package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.Movimiento;

import java.util.List;

/** Kardex. Solo se insertan filas; las consultas con filtros se agregan en la fase 5. */
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByIdCompraOrderByIdMovimientoAsc(Integer idCompra);
}
