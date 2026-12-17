package course.catalog;

import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> invalidField(MethodArgumentNotValidException ex) {
        var error = ex.getBindingResult().getFieldError();
        return ResponseEntity.badRequest().body(Map.of("error", error.getDefaultMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<?> badRequest() {
        return ResponseEntity.badRequest().body(Map.of("error", "Проверьте JSON и формат id"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<?> missing() {
        return ResponseEntity.status(404).body(Map.of("error", "Товар не найден"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> duplicate() {
        return ResponseEntity.status(409).body(Map.of("error", "Артикул уже занят"));
    }
}
