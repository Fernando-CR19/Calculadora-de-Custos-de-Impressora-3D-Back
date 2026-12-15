package com.Geek3DShop.Calculadora_3D.filamento.service;

import com.Geek3DShop.Calculadora_3D.filamento.dto.CreateFilamentoRequestDto;
import com.Geek3DShop.Calculadora_3D.filamento.dto.FilamentoResponseDto;
import com.Geek3DShop.Calculadora_3D.filamento.dto.UpdateFilamentoDto;
import com.Geek3DShop.Calculadora_3D.filamento.entity.Filamento;
import com.Geek3DShop.Calculadora_3D.filamento.repository.FilamentoRepository;
import com.Geek3DShop.Calculadora_3D.material.entity.Material;
import com.Geek3DShop.Calculadora_3D.material.repository.MaterialRepository;
import com.Geek3DShop.Calculadora_3D.shared.exception.ResourceAlreadyExistsException;
import com.Geek3DShop.Calculadora_3D.shared.exception.ResourceNotFoundException;
import com.Geek3DShop.Calculadora_3D.usuario.entity.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FilamentoService {
    private final FilamentoRepository filamentoRepository;
    private final MaterialRepository materialRepository;

    public FilamentoService(FilamentoRepository filamentoRepository, MaterialRepository materialRepository) {
        this.filamentoRepository = filamentoRepository;
        this.materialRepository = materialRepository;
    }

    @Transactional
    public FilamentoResponseDto createFilamento(Usuario usuario, CreateFilamentoRequestDto filamentoDto) {
        Material material = materialRepository.findByUuidAndUsuarioAndActiveTrueAndDeletedFalse(filamentoDto.uuidMaterial(), usuario).orElseThrow(
                () -> new ResourceNotFoundException("Material: " + filamentoDto.uuidMaterial() + " não encontrado")
        );

        if (filamentoRepository.existsByMaterialAndCorIgnoreCaseAndDeletedFalse(material, filamentoDto.cor())) {
            throw new ResourceAlreadyExistsException("Já existe um filamento: " + filamentoDto.cor() + " de " + material.getNome() + ".");
        }

        var entity = new Filamento(usuario, filamentoDto.cor(), filamentoDto.precoKg(), material);
        filamentoRepository.save(entity);
        return FilamentoResponseDto.from(entity);
    }

    @Transactional(readOnly = true)
    public List<FilamentoResponseDto> listFilamentos(Usuario usuario) {
        var list = filamentoRepository.findByUsuarioAndActiveTrueAndDeletedFalseOrderByMaterialNomeAscCorAsc(usuario);
        return list.stream().map(FilamentoResponseDto::from).toList();
    }

    @Transactional
    public FilamentoResponseDto updateFilamento(Usuario usuario, UUID uuid, UpdateFilamentoDto filamentoDto) {
        Filamento filamento = filamentoRepository.findByUsuarioAndUuidAndActiveTrueAndDeletedFalse(usuario, uuid).orElseThrow(
                () -> new ResourceNotFoundException("Filamento: " + uuid + " não encontrado")
        );

        Material material = materialRepository.findByUuidAndUsuarioAndActiveTrueAndDeletedFalse(filamentoDto.uuidMaterial(), usuario).orElseThrow(
                () -> new ResourceNotFoundException("Material: " + filamentoDto.uuidMaterial() + " não encontrado")
        );

        if (filamentoRepository.existsByMaterialAndCorIgnoreCaseAndDeletedFalseAndUuidNot(material, filamentoDto.cor(), uuid)) {
            throw new ResourceAlreadyExistsException("Já existe um filamento: " + filamentoDto.cor() + " de " + material.getNome() + ".");
        }

        filamento.setCor(filamentoDto.cor());
        filamento.setPrecoKg(filamentoDto.precoKg());
        filamento.setMaterial(material);

        filamentoRepository.save(filamento);

        return FilamentoResponseDto.from(filamento);
    }

    @Transactional
    public void deleteFilamento(Usuario usuario, UUID uuid) {
        Filamento filamento = filamentoRepository.findByUsuarioAndUuidAndActiveTrueAndDeletedFalse(usuario, uuid).orElseThrow(
                () -> new ResourceNotFoundException("Filamento: " + uuid + " não encontrado")
        );

        filamento.setActive(false);
        filamento.setDeleted(true);

        filamentoRepository.save(filamento);
    }
}