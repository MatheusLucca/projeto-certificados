package com.certificados.mapper;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GenericMapper {

    private static final ModelMapper modelMapper;

    static {
        modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE)
                .setImplicitMappingEnabled(true)
                .setSkipNullEnabled(true);

        // Registrar aqui quaisquer configurações adicionais de mapeamento
        configureSpecificMappings();
    }

    private static void configureSpecificMappings() {
        // Registre aqui mapeamentos específicos para evitar problemas com ciclos
        // Exemplo:
        // modelMapper.typeMap(Aluno.class, AlunoDTO.class)
        //     .addMappings(mapper -> {
        //         // Mapear campos específicos ou resolver problemas de ciclos
        //     });
    }

    /**
     * Converte uma entidade para seu respectivo DTO
     */
    public static <D, E> D toDTO(E entity, Class<D> dtoClass) {
        if (entity == null) {
            return null;
        }
        return modelMapper.map(entity, dtoClass);
    }

    /**
     * Converte um DTO para sua respectiva entidade
     */
    public static <D, E> E toEntity(D dto, Class<E> entityClass) {
        if (dto == null) {
            return null;
        }
        return modelMapper.map(dto, entityClass);
    }

    /**
     * Converte uma coleção de entidades para DTOs
     */
    public static <D, E> List<D> toDTOList(Collection<E> entityCollection, Class<D> dtoClass) {
        return entityCollection.stream()
                .map(entity -> toDTO(entity, dtoClass))
                .collect(Collectors.toList());
    }

    /**
     * Converte uma coleção de entidades para um Set de DTOs
     */
    public static <D, E> Set<D> toDTOSet(Collection<E> entityCollection, Class<D> dtoClass) {
        return entityCollection.stream()
                .map(entity -> toDTO(entity, dtoClass))
                .collect(Collectors.toSet());
    }

    /**
     * Acesso ao ModelMapper para configurações adicionais em tempo de execução
     */
    public static ModelMapper getModelMapper() {
        return modelMapper;
    }
}