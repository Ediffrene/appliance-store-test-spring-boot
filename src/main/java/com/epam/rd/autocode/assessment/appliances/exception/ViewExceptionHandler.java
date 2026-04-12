package com.epam.rd.autocode.assessment.appliances.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.List;

@ControllerAdvice
public class ViewExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ViewExceptionHandler.class);

    private final MessageSource messageSource;

    public ViewExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String getMessage(String key, Object[] args) {
        return messageSource.getMessage(
                key,
                args,
                LocaleContextHolder.getLocale()
        );
    }

    @ExceptionHandler({EntityNotFoundException.class, NotFoundException.class, NoHandlerFoundException.class})
    public String handleNotFound(Exception ex, Model model) {
        String messageKey = (ex instanceof NotFoundException)
                ? ((NotFoundException) ex).getMessageKey()
                : "error.notfound";
        Object[] args = (ex instanceof NotFoundException)
                ? ((NotFoundException) ex).getArgs()
                : null;

        String localizedMessage = getMessage(messageKey, args);
        model.addAttribute("errorMessage", localizedMessage);

        log.warn("NotFoundException handled: {} | Original message: {}", localizedMessage, ex.getMessage(), ex);

        return "error/404";
    }

    @ExceptionHandler(PermissionDenied.class)
    public String handleForbidden(PermissionDenied ex, Model model) {
        String localizedMessage = getMessage(ex.getMessageKey(), ex.getArgs());
        model.addAttribute("errorMessage", localizedMessage);

        log.warn("PermissionDenied handled: {} | Original message: {}", localizedMessage, ex.getMessage(), ex);

        return "error/403";
    }

    @ExceptionHandler(ValidationException.class)
    public String handleValidation(ValidationException ex, Model model, Locale locale) {

        String message = messageSource.getMessage(ex.getMessageKey(), ex.getArgs(), locale);

        model.addAttribute("error", message);

        return "error/validation";
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidation(MethodArgumentNotValidException ex, Model model) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> getMessage(err.getDefaultMessage(), null))
                .collect(Collectors.toList());

        model.addAttribute("errors", errors);

        log.info("Validation errors: {}", errors, ex);

        return "error/validation";
    }

    @ExceptionHandler(Exception.class)
    public String handleOther(Exception ex, Model model) {
        String localizedMessage = getMessage("error.internal", null);
        model.addAttribute("errorMessage", localizedMessage);

        log.error("Unhandled exception: {} | Original message: {}", localizedMessage, ex.getMessage(), ex);

        return "error/500";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResource(NoResourceFoundException ex, HttpServletRequest request, Model model) {
        String uri = request.getRequestURI();

        if (uri.startsWith("/.well-known")) {
            log.warn("Resource not found: {}", ex.getMessage());
            return "error/404";
        }
        else {
            return handleNotFound(ex, model);
        }
    }
}