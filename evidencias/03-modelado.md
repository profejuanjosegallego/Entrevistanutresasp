# Pregunta 3. Modelado de la información

## Estados permitidos

```java
public enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}
```

## Clase `Novedad`

```java
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "novedades")
public class Novedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de guía es obligatorio")
    @Column(nullable = false, length = 20)
    private String numeroGuia;

    @Column(length = 100)
    private String nombreTransportador;

    @Column(length = 80)
    private String municipio;

    @NotBlank(message = "La descripción es obligatoria")
    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoNovedad estado;

    public Novedad() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }

    public String getNombreTransportador() { return nombreTransportador; }
    public void setNombreTransportador(String nombreTransportador) { this.nombreTransportador = nombreTransportador; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public EstadoNovedad getEstado() { return estado; }
    public void setEstado(EstadoNovedad estado) { this.estado = estado; }
}
```

> `@NotBlank` requiere la dependencia `spring-boot-starter-validation`.

## Justificación de los tipos de datos

| Atributo | Tipo | Por qué |
|---|---|---|
| `id` | `Long` | Número único que genera la BD automáticamente y no se repite |
| `numeroGuia` | `String` | Es un código, no una cantidad: puede tener letras, guiones o ceros al inicio |
| `nombreTransportador`, `municipio` | `String` | Son texto |
| `descripcion` | `String` | Texto libre, con longitud máxima para controlar el tamaño |
| `fechaRegistro` | `LocalDateTime` | Guarda fecha y hora. Es la API moderna de Java y no se puede modificar después (`updatable = false`) |
| `estado` | `enum` | Solo permite los tres estados de la empresa. Con `EnumType.STRING` se guarda el nombre y no un número, así no se daña si se reordena el enum |

**Encapsulamiento:** atributos `private` con getters y setters, más un
constructor vacío que exige JPA.