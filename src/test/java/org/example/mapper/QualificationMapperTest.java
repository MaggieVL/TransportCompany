package org.example.mapper;

import org.example.dto.QualificationResponseDto;
import org.example.entity.Qualification;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QualificationMapperTest {

    @Test
    public void givenQualification_whenToResponseDto_thenReturnQualificationResponseDto() {
        Qualification qualification = new Qualification();
        qualification.setId(7L);
        qualification.setName("CATEGORY_C");

        QualificationResponseDto result =
                QualificationMapper.toResponseDto(qualification);

        assertNotNull(result);
        assertEquals(7L, result.getId());
        assertEquals("CATEGORY_C", result.getName());
    }

    @Test
    public void givenMultipleQualifications_whenToResponseDtos_thenReturnAllQualificationResponseDtos() {
        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Qualification hazmat = new Qualification();
        hazmat.setId(8L);
        hazmat.setName("HAZMAT");

        Qualification tanker = new Qualification();
        tanker.setId(13L);
        tanker.setName("TANKER_TRANSPORT");

        Set<Qualification> qualifications = Set.of(category, hazmat, tanker);

        Set<QualificationResponseDto> result =
                QualificationMapper.toResponseDtos(qualifications);

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(7L, "CATEGORY_C"),
                new QualificationResponseDto(8L, "HAZMAT"),
                new QualificationResponseDto(13L, "TANKER_TRANSPORT")
        );

        assertEquals(expected, result);
    }

    @Test
    public void givenEmptyQualifications_whenToResponseDtos_thenReturnEmptySet() {
        Set<Qualification> qualifications = Set.of();

        Set<QualificationResponseDto> result =
                QualificationMapper.toResponseDtos(qualifications);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void givenQualifications_whenToResponseDtos_thenReturnUnmodifiableSet() {
        Qualification qualification = new Qualification();
        qualification.setId(7L);
        qualification.setName("CATEGORY_C");

        Set<QualificationResponseDto> result =
                QualificationMapper.toResponseDtos(Set.of(qualification));

        QualificationResponseDto additional =
                new QualificationResponseDto(8L, "HAZMAT");

        assertThrows(UnsupportedOperationException.class,
                () -> result.add(additional));

        assertThrows(UnsupportedOperationException.class,
                result::clear);

        assertEquals(
                Set.of(new QualificationResponseDto(7L, "CATEGORY_C")),
                result
        );
    }

    @Test
    public void givenMultipleQualifications_whenToIds_thenReturnAllQualificationIds() {
        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Qualification hazmat = new Qualification();
        hazmat.setId(8L);
        hazmat.setName("HAZMAT");

        Qualification tanker = new Qualification();
        tanker.setId(13L);
        tanker.setName("TANKER_TRANSPORT");

        Set<Qualification> qualifications = Set.of(category, hazmat, tanker);

        Set<Long> result = QualificationMapper.toIds(qualifications);

        assertEquals(Set.of(7L, 8L, 13L), result);
    }

    @Test
    public void givenEmptyQualifications_whenToIds_thenReturnEmptySet() {
        Set<Qualification> qualifications = Set.of();

        Set<Long> result = QualificationMapper.toIds(qualifications);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


}