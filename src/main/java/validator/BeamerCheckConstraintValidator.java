package validator;

import domain.Event;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class BeamerCheckConstraintValidator implements ConstraintValidator<ValidBeamerCheck, Event> 
{
	@Override
    public void initialize(ValidBeamerCheck constraintAnnotation) {}
	
	@Override
    public boolean isValid(Event event, ConstraintValidatorContext context) {
		
		if (event == null) return true;
		boolean isValid = true;
		
		// Beamercode validation
		// =====================
		String beamercode = event.getBeamercode();
		if (beamercode != null && !beamercode.isBlank()) {
            if (!beamercode.matches("\\d{4}")) {
            	isValid = false;
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("{validation.beamercode.Pattern.message}")
                    .addPropertyNode("beamercode")
                    .addConstraintViolation();
            }
        }
		
		// Beamercheck validation
		// =====================
		int beamercheck = event.getBeamercheck();
		if (beamercheck != 0 && (beamercheck < 10 || beamercheck > 99)) {
			isValid = false;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("{validation.beamercheck.range.message}")
                .addPropertyNode("beamercheck")
                .addConstraintViolation();
        }
		
		if ((beamercode == null || beamercode.isBlank()) && beamercheck != 0) {
			isValid = false;
	        context.disableDefaultConstraintViolation();
	        context.buildConstraintViolationWithTemplate("{validation.beamercode.required.message}")
	            .addPropertyNode("beamercode")
	            .addConstraintViolation();
	    }

	    if (beamercode != null && !beamercode.isBlank() && beamercheck == 0) {
	    	isValid = false;
	        context.disableDefaultConstraintViolation();
	        context.buildConstraintViolationWithTemplate("{validation.beamercheck.required.message}")
	            .addPropertyNode("beamercheck")
	            .addConstraintViolation();
	    }
	    
	    if (beamercode != null && !beamercode.isBlank() && beamercheck != 0) {
	    	if (beamercheck != Integer.parseInt(beamercode) % 97) {
                isValid = false;
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("{validation.beamercheck.invalid.message}")
                        .addPropertyNode("beamercheck")
                        .addConstraintViolation();
            }
	    }
		
		return isValid;
    }
}
