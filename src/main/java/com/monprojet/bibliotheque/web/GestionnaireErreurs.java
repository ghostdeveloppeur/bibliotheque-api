package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.exception.*;
import com.monprojet.bibliotheque.web.dto.ErreurResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler({
            LivreIntrouvableException.class,
            MembreIntrouvableException.class,
            EmpruntIntrouvableException.class
    })
    public ResponseEntity<ErreurResponse> gererIntrouvable(BibliothequeException ex, HttpServletRequest request) {
        return construireReponse(HttpStatus.NOT_FOUND, ex, request);
    }

    @ExceptionHandler({
            LivreIndisponibleException.class,
            LimiteEmpruntsAtteinteException.class,
            EmpruntDejaRenduException.class,
            DoublonException.class
    })
    public ResponseEntity<ErreurResponse> gererConflit(RuntimeException ex, HttpServletRequest request) {
        return construireReponse(HttpStatus.CONFLICT, ex, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurResponse> gererDonneeInvalide(IllegalArgumentException ex, HttpServletRequest request) {
        return construireReponse(HttpStatus.BAD_REQUEST, ex, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurResponse> gererJsonInvalide(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return construireReponse(HttpStatus.BAD_REQUEST, ex, request);
    }

    private ResponseEntity<ErreurResponse> construireReponse(
            HttpStatus statut,
            Exception ex,
            HttpServletRequest request) {

        ErreurResponse erreur = new ErreurResponse(
                LocalDateTime.now(),
                statut.value(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(statut).body(erreur);
    }
}
