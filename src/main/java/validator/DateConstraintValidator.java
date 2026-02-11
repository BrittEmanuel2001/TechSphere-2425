package validator;

import java.time.LocalDate;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateConstraintValidator implements ConstraintValidator<ValidDate, LocalDate> 
{
	private LocalDate earliestDate;
	private LocalDate latestDate;
	
	@Override
	public void initialize(ValidDate constraintAnnotation) {
		earliestDate = LocalDate.parse(constraintAnnotation.earliestDate());
		latestDate = LocalDate.parse(constraintAnnotation.latestDate());
	}

	@Override
	public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
		if(date == null) return true;
		return !date.isBefore(earliestDate) && !date.isAfter(latestDate);
	}
}
