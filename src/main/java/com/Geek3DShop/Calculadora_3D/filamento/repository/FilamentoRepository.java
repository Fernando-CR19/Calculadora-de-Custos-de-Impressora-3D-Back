package com.Geek3DShop.Calculadora_3D.filamento.repository;

import com.Geek3DShop.Calculadora_3D.filamento.entity.Filamento;
import com.Geek3DShop.Calculadora_3D.material.entity.Material;
import com.Geek3DShop.Calculadora_3D.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FilamentoRepository extends JpaRepository<Filamento, Integer> {

    boolean existsByMaterialAndCorIgnoreCaseAndDeletedFalse(Material material, String cor);

    List<Filamento> findByUsuarioAndActiveTrueAndDeletedFalseOrderByMaterialNomeAscCorAsc(Usuario usuario);

    Optional<Filamento> findByUsuarioAndUuidAndActiveTrueAndDeletedFalse(Usuario usuario, UUID uuid);

    boolean existsByMaterialAndCorIgnoreCaseAndDeletedFalseAndUuidNot(Material material, String cor, UUID uuid);

    @Modifying
    @Query("UPDATE Filamento f SET f.active = false, f.deleted = true WHERE f.material.id = :materialId")
    void softDeleteFilamento(Integer materialId);
}
