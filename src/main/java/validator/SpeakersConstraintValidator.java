package validator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import domain.Speaker;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SpeakersConstraintValidator implements ConstraintValidator<ValidSpeakers, List<Speaker>> {

	@Override
    public void initialize(ValidSpeakers constraintAnnotation) {}
	
	@Override
    public boolean isValid(List<Speaker> speakers, ConstraintValidatorContext context) {
        if (speakers == null) return true;
        
        if (speakers.size() > 3) return false;

        Set<Long> seenIds = new HashSet<>();
        for (Speaker speaker : speakers)
            if (speaker != null && !seenIds.add(speaker.getId()))
                return false;
        
        return true;
    }

}
