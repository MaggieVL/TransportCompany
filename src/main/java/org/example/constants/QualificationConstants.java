package org.example.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QualificationConstants {

    public static final Set<String> DRIVING_CATEGORIES = Set.of(
            "CATEGORY_B",
            "CATEGORY_C1",
            "CATEGORY_C",
            "CATEGORY_CE",
            "CATEGORY_D1",
            "CATEGORY_D",
            "CATEGORY_DE"
    );

    public static final Set<String> ADDITIONAL_QUALIFICATIONS = Set.of(
            "HAZMAT",
            "FLAMMABLE",
            "HEAVY_CARGO",
            "PASSENGERS_OVER_12",
            "OVERSIZED_CARGO",
            "TANKER_TRANSPORT"
    );
}