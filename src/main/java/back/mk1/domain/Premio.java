package back.mk1.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "premios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Premio {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nombre;

	private String descripcion;

	private Integer rachaRequerida;


}
