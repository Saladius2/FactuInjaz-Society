package com.factuinjaz.society.mapper;

import com.factuinjaz.society.dto.SocietyRequest;
import com.factuinjaz.society.dto.SocietyResponse;
import com.factuinjaz.society.entity.Society;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SocietyMapper {

    SocietyResponse toResponse(Society society);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Society toEntity(SocietyRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(SocietyRequest request, @MappingTarget Society society);
}
