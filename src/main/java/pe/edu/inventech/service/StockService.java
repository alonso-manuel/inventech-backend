package pe.edu.inventech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.InventarioRepository;
import pe.edu.inventech.repository.MovimientoRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.util.function.Consumer;

/**
 * Único punto que modifica el stock. Cada cambio actualiza la tabla inventario y escribe
 * una fila en el kardex (movimiento) con el stock anterior y el resultante.
 * Debe llamarse dentro de la transacción de la operación (compra, salida, traslado...):
 * si algo falla después, se revierte todo junto.
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class StockService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;

    public StockService(InventarioRepository inventarioRepository, MovimientoRepository movimientoRepository,
                        UsuarioRepository usuarioRepository) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Aplica un movimiento de stock.
     *
     * @param origen completa el documento que originó el movimiento (ej. m -> m.setIdCompra(id))
     * @throws ReglaNegocioException 409 si una salida deja el stock en negativo
     */
    public Movimiento registrar(Producto producto, Almacen almacen, TipoMovimiento tipo, int cantidad,
                                BigDecimal costoUnitario, String motivo, Integer idUsuario,
                                Consumer<Movimiento> origen) {
        Inventario inv = inventarioRepository
                .findByProductoIdProductoAndAlmacenIdAlmacen(producto.getIdProducto(), almacen.getIdAlmacen())
                .orElseGet(() -> nuevoInventario(producto, almacen));

        int anterior = inv.getStock();
        int resultante = tipo.esEntrada() ? anterior + cantidad : anterior - cantidad;
        if (resultante < 0) {
            throw new ReglaNegocioException("Stock insuficiente de " + producto.getSku() + " en "
                    + almacen.getNombre() + ": hay " + anterior + " y se requieren " + cantidad);
        }
        inv.setStock(resultante);
        inventarioRepository.save(inv);

        Movimiento m = new Movimiento();
        m.setProducto(producto);
        m.setAlmacen(almacen);
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setStockAnterior(anterior);
        m.setStockResultante(resultante);
        m.setCostoUnitario(costoUnitario);
        m.setMotivo(motivo);
        m.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        if (origen != null) {
            origen.accept(m);
        }
        return movimientoRepository.save(m);
    }

    private Inventario nuevoInventario(Producto producto, Almacen almacen) {
        Inventario inv = new Inventario();
        inv.setProducto(producto);
        inv.setAlmacen(almacen);
        inv.setStock(0);
        return inv;
    }
}
