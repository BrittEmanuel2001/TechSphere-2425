package service;

import domain.Speaker;

public interface SpeakerService {
	Speaker updateExistingSpeaker(Speaker updatedSpeakerData, Long speakerId);
	Speaker addSpeaker(Speaker speaker);
}
