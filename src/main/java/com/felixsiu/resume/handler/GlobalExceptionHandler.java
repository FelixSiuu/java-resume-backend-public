package com.felixsiu.resume.handler;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.ErrorMessageResolver;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.vo.BaseVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
		
		@Autowired
		private ErrorMessageResolver errorMessageResolver;
		
		@ExceptionHandler(BusinessException.class)
		public ResponseEntity<BaseVo<?>> handleBusinessException(BusinessException e) {
				String resolvedMessage = errorMessageResolver.resolve(e.getCode());
				log.warn("Business error [{}]: {}", e.getCode(), resolvedMessage);
				return ResponseEntity
								.status(e.getStatus())
								.body(BaseVo.fail(e.getCode(), resolvedMessage, e.getData()));
		}
		
		@ExceptionHandler(MethodArgumentNotValidException.class)
		public ResponseEntity<BaseVo<?>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
				FieldError fieldError = e.getBindingResult().getFieldError();
				String resolvedMessage = (fieldError != null) ? fieldError.getDefaultMessage() : errorMessageResolver.resolve(ErrorMap.VALIDATION_FAILED.getCode());
				log.warn("Validation failed: {}", resolvedMessage);
				return ResponseEntity
								.status(ErrorMap.VALIDATION_FAILED.getStatus())
								.body(BaseVo.fail(ErrorMap.VALIDATION_FAILED.getCode(), resolvedMessage));
		}
		
		@ExceptionHandler(DuplicateKeyException.class)
		public ResponseEntity<BaseVo<?>> handleDuplicateKeyException(DuplicateKeyException e) {
				ErrorMap error = ErrorMap.DUPLICATE_KEY;
				String resolvedMessage = errorMessageResolver.resolve(error.getCode());
				log.warn("Duplicate key: {}", resolvedMessage);
				return ResponseEntity
								.status(error.getStatus())
								.body(BaseVo.fail(error.getCode(), resolvedMessage));
		}
		
		@ExceptionHandler(Exception.class)
		public ResponseEntity<BaseVo<?>> handleException(Exception e) {
				ErrorMap error = ErrorMap.INTERNAL_ERROR;
				String resolvedMessage = errorMessageResolver.resolve(error.getCode());
				log.error("Unhandled exception", e);
				return ResponseEntity
								.status(error.getStatus())
								.body(BaseVo.fail(error.getCode(), resolvedMessage));
		}
}
