package com.Geek3DShop.Calculadora_3D.impressora.service;

import com.Geek3DShop.Calculadora_3D.impressora.dto.CreateImpressoraRequestDto;
import com.Geek3DShop.Calculadora_3D.impressora.dto.ImpressoraResponseDto;
import com.Geek3DShop.Calculadora_3D.impressora.dto.UpdateImpressoraDto;
import com.Geek3DShop.Calculadora_3D.impressora.entity.Impressora;
import com.Geek3DShop.Calculadora_3D.impressora.repository.ImpressoraRepository;
import com.Geek3DShop.Calculadora_3D.shared.exception.ResourceAlreadyExistsException;
import com.Geek3DShop.Calculadora_3D.shared.exception.ResourceNotFoundException;
import com.Geek3DShop.Calculadora_3D.usuario.entity.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ImpressoraService {
    private final ImpressoraRepository impressoraRepository;

    public ImpressoraService(ImpressoraRepository impressoraRepository) {
        this.impressoraRepository = impressoraRepository;
    }

    @Transactional
    public ImpressoraResponseDto createImpressora(Usuario usuario, CreateImpressoraRequestDto impressoraRequestDto) {
        boolean impressoraAlreadyExists = impressoraRepository.existsByUsuarioAndNomeIgnoreCaseAndDeletedFalse(usuario, impressoraRequestDto.nome());

        if (impressoraAlreadyExists) {
            throw new ResourceAlreadyExistsException("A impressora: " + impressoraRequestDto.nome() + " já está cadastrada.");
        }

        var entity = Impressora.builder()
                .usuario(usuario)
                .nome(impressoraRequestDto.nome())
                .custoAquisicao(impressoraRequestDto.custoAquisicao())
                .vidaUtilHoras(impressoraRequestDto.vidaUtilHoras())
                .potenciaMediaAmsW(impressoraRequestDto.potenciaMediaAmsW())
                .build();

        var entitySaved = impressoraRepository.save(entity);

        return ImpressoraResponseDto.from(entitySaved);
    }

    @Transactional(readOnly = true)
    public List<ImpressoraResponseDto> listImpressoras(Usuario usuario) {
        var list = impressoraRepository.findByUsuarioAndActiveTrueAndDeletedFalseOrderByNomeAsc(usuario);
        return list.stream().map(ImpressoraResponseDto::from).toList();
    }

    @Transactional
    public ImpressoraResponseDto updateImpressora(Usuario usuario, UUID uuid, UpdateImpressoraDto updateImpressoraDto) {
        Impressora impressora = impressoraRepository.findByUsuarioAndUuidAndActiveTrueAndDeletedFalse(usuario, uuid).orElseThrow(
                () -> new ResourceNotFoundException("Impressora: " + uuid + " não foi encontrada")
        );

        boolean impressoraAlreadyExists = impressoraRepository.existsByUsuarioAndNomeIgnoreCaseAndUuidNotAndDeletedFalse(usuario, updateImpressoraDto.nome(), uuid);

        if (impressoraAlreadyExists) {
            throw new ResourceAlreadyExistsException("A impressora: " + updateImpressoraDto.nome() + " já está cadastrada.");
        }

        impressora.setNome(updateImpressoraDto.nome());
        impressora.setCustoAquisicao(updateImpressoraDto.custoAquisicao());
        impressora.setVidaUtilHoras(updateImpressoraDto.vidaUtilHoras());
        impressora.setPotenciaMediaAmsW(updateImpressoraDto.potenciaMediaAmsW());

        impressoraRepository.save(impressora);

        return ImpressoraResponseDto.from(impressora);
    }

    @Transactional
    public void deleteImpressora(Usuario usuario, UUID uuid) {
        Impressora impressora = impressoraRepository.findByUsuarioAndUuidAndActiveTrueAndDeletedFalse(usuario, uuid).orElseThrow(
                () -> new ResourceNotFoundException("Impressora: " + uuid + " não foi encontrada")
        );

        impressora.setActive(false);
        impressora.setDeleted(true);

        impressoraRepository.save(impressora);
    }
}
