package validator;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = SpeakersConstraintValidator.class)
@Target({FIELD})
@Retention(RUNTIME)
public @interface ValidSpeakers {
	String message() default "{validator.validSpeakers}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
