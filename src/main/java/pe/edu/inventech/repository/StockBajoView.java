package pe.edu.inventech.repository;

/** Fila de la vista vw_stock_bajo (proyección de una consulta nativa). */
public interface StockBajoView {

    Integer getIdProducto();

    String getSku();

    String getProducto();

    Integer getStockMinimo();

    Integer getStockTotal();
}
