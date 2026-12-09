package com.civictrack.web;

import com.civictrack.exception.ConflictException;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NotFoundException exception, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler({InvalidWorkflowException.class, ConflictException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalid(RuntimeException exception, Model model) {
        model.addAttribute("status", 400);
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String dataConflict(Model model) {
        model.addAttribute("status", 409);
        model.addAttribute("message", "A related record changed while you were working. Refresh the page and try again.");
        return "error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String uploadTooLarge(Model model) {
        model.addAttribute("status", 413);
        model.addAttribute("message", "The image is larger than the 5 MB upload limit.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpected(Exception exception, Model model) {
        log.error("Unhandled request error", exception);
        model.addAttribute("status", 500);
        model.addAttribute("message", "We could not complete that request. Please try again.");
        return "error";
    }
}
