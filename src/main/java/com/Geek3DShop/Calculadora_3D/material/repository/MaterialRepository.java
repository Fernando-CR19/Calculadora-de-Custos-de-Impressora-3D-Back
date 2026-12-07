package com.Geek3DShop.Calculadora_3D.material.repository;

import com.Geek3DShop.Calculadora_3D.material.entity.Material;
import com.Geek3DShop.Calculadora_3D.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Integer> {

    Optional<Material> findByUuidAndUsuarioAndActiveTrueAndDeletedFalse(UUID uuid, Usuario usuario);

    boolean existsByUsuarioAndNomeIgnoreCaseAndDeletedFalse(Usuario usuario, String nome);

    boolean existsByNomeIgnoreCaseAndDeletedFalseAndUsuarioAndUuidNot(String nome, Usuario usuario, UUID uuid);

    List<Material> findByUsuarioAndActiveTrueAndDeletedFalseOrderByNomeAsc(Usuario usuario);
}
