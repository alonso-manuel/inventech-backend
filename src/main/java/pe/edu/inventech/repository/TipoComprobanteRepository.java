package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.TipoComprobante;

import java.util.List;

public interface TipoComprobanteRepository extends JpaRepository<TipoComprobante, Integer> {

    List<TipoComprobante> findAllByOrderByIdTipoComprobanteAsc();
}
