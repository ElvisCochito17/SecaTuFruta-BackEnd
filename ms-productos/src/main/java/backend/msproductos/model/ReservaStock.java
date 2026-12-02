package backend.msproductos.model;

import jakarta.persistence.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reserva idempotente, persistida en la misma BD que el catálogo. */
@Entity
@Table(name = "reservas_stock")
public class ReservaStock {
    @Id @Column(length = 36)
    private String clave;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String firma;
    @Column(nullable = false)
    private int total;
    @Column(nullable = false, length = 1000)
    private String detalle;
    @Column(nullable = false)
    private boolean liberada;
    @ElementCollection
    @CollectionTable(name = "reservas_stock_items", joinColumns = @JoinColumn(name = "clave"))
    @MapKeyColumn(name = "producto_id")
    @Column(name = "cantidad", nullable = false)
    private Map<Long, Integer> items = new LinkedHashMap<>();

    protected ReservaStock() {}
    public ReservaStock(String clave, String firma, int total, String detalle, Map<Long,Integer> items) {
        this.clave = clave;
        this.firma = firma;
        this.total = total;
        this.detalle = detalle;
        this.items.putAll(items);
    }
    public String getFirma() { return firma; }
    public int getTotal() { return total; }
    public String getDetalle() { return detalle; }
    public boolean isLiberada() { return liberada; }
    public void marcarLiberada() { liberada = true; }
    public Map<Long,Integer> getItems() { return items; }
}
