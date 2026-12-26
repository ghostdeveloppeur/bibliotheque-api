package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.exception.*;
import com.monprojet.bibliotheque.web.dto.ErreurResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> gererValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return construireReponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> gererContrainteBase(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {
        return construireReponse(HttpStatus.CONFLICT, "Cette donnée existe déjà", request);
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

    private ResponseEntity<ErreurResponse> construireReponse(
            HttpStatus statut,
            String message,
            HttpServletRequest request) {
        ErreurResponse erreur = new ErreurResponse(
                LocalDateTime.now(),
                statut.value(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(statut).body(erreur);
    }
}
