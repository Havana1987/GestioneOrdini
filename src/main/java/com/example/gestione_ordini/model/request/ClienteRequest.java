package com.example.gestione_ordini.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ClienteRequest {
    @NotBlank
    @Size(min = 2, max = 50)
    @Schema(description = "Nome Cliente", example = "Stefano")
    private String nome;

    @NotBlank
    @Size(min = 2, max = 50)
    @Schema(description = "Cognome Cliente", example = "Bianchi")
    private String cognome;

    @NotBlank
    @Email
    @Size(max = 100)
    @Schema(description = "Email di contatto", example = "stefano.bianchi@abc.com")
    private String email;

    @Size(max = 20)
    @Schema(description = "Telefono", example = "02 80274568")
    private String telefono;

    @NotBlank
    @Size(min = 5, max = 120)
    @Schema(description = "Indirizzo", example = "Via Dei Tigli, 25")
    private String indirizzo;

    @NotBlank
    @Size(min = 2, max = 50)
    @Schema(description = "Città", example = "Milano")
    private String citta;

    @NotBlank
    @Schema(description = "CAP", example = "20100")
    @Pattern(regexp = "([0-9]{5})")
    private String cap;
}
