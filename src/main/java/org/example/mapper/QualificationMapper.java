package org.example.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.QualificationResponseDto;
import org.example.entity.Qualification;

import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QualificationMapper {

    public static QualificationResponseDto toResponseDto(Qualification qualification) {
        return new QualificationResponseDto(
                qualification.getId(),
                qualification.getName()
        );
    }

    public static Set<QualificationResponseDto> toResponseDtos(
            Set<Qualification> qualifications) {

        Set<QualificationResponseDto> responseDtos = new HashSet<>();

        for (Qualification qualification : qualifications) {
            responseDtos.add(toResponseDto(qualification));
        }

        return Set.copyOf(responseDtos);
    }

    public static Set<Long> toIds(Set<Qualification> qualifications) {
        Set<Long> ids = new HashSet<>();

        for (Qualification qualification : qualifications) {
            ids.add(qualification.getId());
        }

        return ids;
    }
}