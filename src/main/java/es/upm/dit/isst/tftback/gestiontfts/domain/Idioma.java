package es.upm.dit.isst.tftback.gestiontfts.domain;

import java.util.*;

import com.fasterxml.jackson.annotation.*;
import es.upm.dit.isst.tftback.common.domain.*;
import lombok.*;

@Getter
public enum Idioma {
    ES(Locale.forLanguageTag("es")),
    EN(Locale.forLanguageTag("en"));

    private final Locale locale;

    Idioma(Locale locale) {
        this.locale = locale;
    }

    @JsonValue
    public String toLanguageTag() {
        return locale.toLanguageTag();
    }

    public static Idioma fromLanguageTag(String languageTag) {
        if (languageTag == null || languageTag.isBlank()) {
            throw new DomainRuleViolation("El idioma es obligatorio.");
        }
        Locale locale = Locale.forLanguageTag(languageTag);
        return switch (locale.getLanguage().toLowerCase(Locale.ROOT)) {
            case "es" -> ES;
            case "en" -> EN;
            default -> throw new DomainRuleViolation("Solo se admiten los idiomas es y en.");
        };
    }
}
