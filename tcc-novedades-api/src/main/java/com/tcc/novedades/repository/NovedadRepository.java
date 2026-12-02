package com.tcc.novedades.repository;

import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NovedadRepository extends JpaRepository<Novedad, Long> {

    List<Novedad> findByEstado(EstadoNovedad estado);
}
