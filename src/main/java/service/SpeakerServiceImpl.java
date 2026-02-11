package service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import domain.Speaker;
import exception.SpeakerAlreadyExistsException;
import repository.SpeakerRepository;

@Service
public class SpeakerServiceImpl implements SpeakerService {

	@Autowired
    private SpeakerRepository speakerRepo;
	
	@Override
	public Speaker updateExistingSpeaker(Speaker updatedSpeakerData, Long speakerId) {
		
		Optional<Speaker> existingSpeakerOpt = speakerRepo.findById(speakerId);
		
		if (existingSpeakerOpt.isPresent()) {
			Speaker existingSpeaker = existingSpeakerOpt.get();
			
			if (!existingSpeaker.getFirstname().equals(updatedSpeakerData.getFirstname()) ||
				    !existingSpeaker.getLastname().equals(updatedSpeakerData.getLastname()))
				checkIfDouble(updatedSpeakerData);
			
			existingSpeaker.setFirstname(updatedSpeakerData.getFirstname());
			existingSpeaker.setLastname(updatedSpeakerData.getLastname());
			return speakerRepo.save(existingSpeaker);
		}
		
		return null;
	}

	@Override
	public Speaker addSpeaker(Speaker speaker) {
		checkIfDouble(speaker);
		return speakerRepo.save(speaker);
	}

	private void checkIfDouble(Speaker speaker) {
		if(speakerRepo.existsByFirstnameAndLastname(speaker.getFirstname(), speaker.getLastname()))
			throw new SpeakerAlreadyExistsException();
	}

}
