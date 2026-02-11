package com.springBoot_ITConference;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import domain.Event;
import domain.Location;
import domain.Speaker;
import domain.MyUser;
import repository.EventRepository;
import repository.LocationRepository;
import repository.SpeakerRepository;
import repository.UserRepository;
import static domain.Role.*;
import static domain.Topic.*;

@Component
public class InitDataConfig implements CommandLineRunner {

	private PasswordEncoder encoder = new BCryptPasswordEncoder();
	
	@Autowired
	private EventRepository eventRepository;
	@Autowired
	private LocationRepository locationRepository;
	@Autowired
	private SpeakerRepository speakerRepository;
	@Autowired
	private UserRepository userRepository;
	
	@Override
	public void run(String... args) {
		
		Location l1 = new Location(0, "A001", 10);
		Location l2 = new Location(0, "B001", 20);
		Location l3 = new Location(0, "C001", 30);
		Location l4 = new Location(0, "D001", 40);
		Location l5 = new Location(0, "E001", 50);
		
		Event e1 = new Event("Webinar: Digitale Transformatie", l1, LocalDate.of(2025, 6, 20), LocalTime.of(10, 0), "1111", 44, 30.00, AI);
		Event e2 = new Event("Masterclass Data Science", l3, LocalDate.of(2025, 6, 19), LocalTime.of(13, 30), "1234", 70, 55.00, BIG_DATA);
		Event e3 = new Event("Introductie Machine Learning", l2, LocalDate.of(2025, 6, 21), LocalTime.of(9, 30), "2222", 88, 40.00, AI);
		Event e4 = new Event("Business Strategy Seminar", l4, LocalDate.of(2025, 6, 20), LocalTime.of(16, 0), "8888", 61, 60.00, DEVOPS);
		Event e5 = new Event("Workshops voor Startups", l5, LocalDate.of(2025, 6, 18), LocalTime.of(11, 0), "5448", 16, 35.00, UI_UX_DESIGN);
		Event e6 = new Event("Cybersecurity Deep Dive", l1, LocalDate.of(2025, 6, 18), LocalTime.of(14, 0), "4598", 39, 30.00, CYBER_SECURITY);
		Event e7 = new Event("Blockchain in Finance", l2, LocalDate.of(2025, 6, 18), LocalTime.of(11, 30), "6666", 70, 55.00, BLOCKCHAIN);
		Event e8 = new Event("DevOps Best Practices", l3, LocalDate.of(2025, 6, 19), LocalTime.of(10, 30), "2489", 64, 40.00, DEVOPS);
		Event e9 = new Event("UX Design Principles", l4, LocalDate.of(2025, 6, 21), LocalTime.of(9, 0), "2001", 61, 60.00, UI_UX_DESIGN);
		Event e10 = new Event("IoT voor Smart Homes", l5, LocalDate.of(2025, 6, 21), LocalTime.of(13, 0), "2002", 62, 35.50, INTERNET_OF_THINGS);
		Event e11 = new Event("AI in de Zorg", l1, LocalDate.of(2025, 6, 20), LocalTime.of(15, 30), "1998", 58, 30.00, AI);
		Event e12 = new Event("Big Data Architectures", l2, LocalDate.of(2025, 6, 19), LocalTime.of(14, 30), "1840", 94, 55.00, BIG_DATA);
		Event e13 = new Event("Blockchain Beyond Bitcoin", l3, LocalDate.of(2025, 6, 18), LocalTime.of(12, 0), "9631", 28, 40.00, BLOCKCHAIN);
		Event e14 = new Event("Secure Coding Workshop", l4, LocalDate.of(2025, 6, 21), LocalTime.of(10, 15), "2000", 60, 60.00, CYBER_SECURITY);
		Event e15 = new Event("IoT en Industrie 4.0", l5, LocalDate.of(2025, 6, 19), LocalTime.of(11, 45), "4598", 39, 35.00, INTERNET_OF_THINGS);
		Event e16 = new Event("IoT en Industrie 4.0", l5, LocalDate.of(2025, 6, 20), LocalTime.of(11, 45), "4598", 39, 35.00, INTERNET_OF_THINGS);
		
		e1.setDescription("In deze sessie duiken we diep in de impact van digitale technologieën op moderne bedrijfsstrategieën. Je leert hoe organisaties wereldwijd zichzelf heruitvinden door het omarmen van digitale transformatie, van cloudoplossingen tot geautomatiseerde processen. We onderzoeken praktijkvoorbeelden van bedrijven die door technologie wendbaarder, klantgerichter en innovatiever zijn geworden. Deze training biedt je inzichten in hoe je digitale tools niet alleen kunt inzetten ter ondersteuning, maar als kernonderdeel van je strategisch plan.");
		e2.setDescription("Deze intensieve training richt zich op het gebruik van data-analyse om zakelijke vraagstukken op te lossen en strategische beslissingen te onderbouwen. We behandelen zowel fundamentele concepten als geavanceerde technieken, waaronder voorspellende modellen, datavisualisatie en machine learning. Door middel van praktijkvoorbeelden en hands-on opdrachten leer je hoe je ruwe data omzet in waardevolle inzichten die je organisatie helpen groeien. Geschikt voor zowel beginnende data-analisten als professionals die hun vaardigheden willen verdiepen.");
		e4.setDescription("DevOps is meer dan een methode – het is een cultuurverandering binnen organisaties. In deze sessie leer je hoe je softwareontwikkeling en IT-operaties naadloos kunt integreren om sneller, stabieler en efficiënter te werken. We behandelen onder andere CI/CD-pijplijnen, geautomatiseerd testen, infrastructuur als code en samenwerking tussen teams. Aan de hand van realistische scenario’s ontdek je hoe je DevOps-principes succesvol implementeert en zo je digitale transformatie een stevige boost geeft.");
		e5.setDescription("Design thinking en gebruikerservaring (UX) zijn cruciale onderdelen van innovatie. Tijdens deze praktische workshops leer je hoe je op een creatieve en mensgerichte manier complexe problemen oplost. Je gaat aan de slag met persona’s, user journeys, prototyping en user testing, en ontdekt hoe empathie en iteratie leiden tot producten en diensten die écht aansluiten bij de behoeften van je gebruikers. Deze sessie is ideaal voor iedereen die betrokken is bij productontwikkeling, UX-design of innovatieprocessen.");
		e6.setDescription("Cybersecurity is vandaag belangrijker dan ooit. In deze uitgebreide training leer je hoe netwerken worden aangevallen én hoe je ze kunt beschermen tegen kwaadwillenden. We behandelen ethisch hacken, penetratietesten, firewalls, encryptie en preventieve beveiligingsmaatregelen. Je krijgt inzicht in hoe hackers denken en handelt, zodat je weerbaarder wordt tegen digitale bedreigingen. Deze sessie biedt zowel theoretische verdieping als hands-on ervaring voor wie zich professioneel wil verdiepen in IT-beveiliging.");
		e7.setDescription("Blockchain wordt vaak geassocieerd met cryptocurrencies, maar de werkelijke kracht ervan reikt veel verder – vooral in de financiële sector. Deze sessie laat zien hoe blockchain zorgt voor meer transparantie, veiligheid en efficiëntie in onder meer betalingsverkeer, kredietverlening en auditing. We bespreken smart contracts, decentralized finance (DeFi) en hoe traditionele instellingen worden uitgedaagd door deze disruptieve technologie. Je ontdekt zowel de kansen als de risico’s van deze revolutionaire verschuiving.");
		e9.setDescription("Een sterke gebruikersinterface en -ervaring vormen de ruggengraat van elk succesvol digitaal product. In deze sessie leer je hoe je intuïtieve, toegankelijke en visueel aantrekkelijke interfaces ontwerpt die gebruikers écht begrijpen. We behandelen fundamentele UX- en UI-principes, best practices in design, het gebruik van wireframes en usability testing. Of je nu ontwerper bent of werkt aan digitale producten, je krijgt praktische tools om de interactie met je doelgroep naar een hoger niveau te tillen.");
		e11.setDescription("Kunstmatige intelligentie speelt een steeds grotere rol in de gezondheidszorg. Van slimme diagnostische tools tot geautomatiseerde administratie en gepersonaliseerde behandelingen – deze technologie transformeert hoe zorgverleners werken en patiënten worden geholpen. In deze sessie verkennen we actuele toepassingen van AI in ziekenhuizen en klinieken, inclusief ethische vraagstukken en regelgeving. Een must voor wie zich wil verdiepen in de toekomst van zorgtechnologie en digitale gezondheid.");
		e13.setDescription("Blockchain biedt veel meer dan alleen toepassingen binnen de wereld van cryptocurrencies. In deze sessie verkennen we innovatieve use cases in sectoren zoals logistiek, vastgoed, gezondheidszorg en overheid. Je leert hoe blockchain bijdraagt aan transparantie, traceerbaarheid en decentralisatie – van het bijhouden van leveringsketens tot het beheren van digitale identiteiten. Aan de hand van inspirerende voorbeelden ontdek je hoe deze technologie nieuwe bedrijfsmodellen mogelijk maakt en bestaande processen fundamenteel verandert.");
		
		e1.changeImage("static/images/EventExample1.jpg", "EventExample1.jpg");
		e3.changeImage("static/images/EventExample1.jpg", "EventExample1.jpg");
		e4.changeImage("static/images/EventExample2.jpg", "EventExample2.jpg");
		e5.changeImage("static/images/EventExample2.jpg", "EventExample2.jpg");
		e7.changeImage("static/images/EventExample3.jpg", "EventExample3.jpg");
		e9.changeImage("static/images/EventExample3.jpg", "EventExample3.jpg");
		
		Speaker s1 = new Speaker(0, "Britt", "Emanuel", null);
		Speaker s2 = new Speaker(0, "Alex", "Emanuel", null);
		Speaker s3 = new Speaker(0, "Maxe", "Adams", null);
		Speaker s4 = new Speaker(0, "Seppe", "Landtsheer", null);
		Speaker s5 = new Speaker(0, "Tom", "van Dijk", null);
		Speaker s6 = new Speaker(0, "Sophie", "Bakker", null);
		Speaker s7 = new Speaker(0, "Jeroen", "Meijer", null);
		Speaker s8 = new Speaker(0, "Eva", "Smit", null);
		Speaker s9 = new Speaker(0, "Peter", "Kramer", null);
		Speaker s10 = new Speaker(0, "Lisa", "Huisman", null);
		
		e1.addSpeaker(s1); e1.addSpeaker(s2);
        e2.addSpeaker(s3); e2.addSpeaker(s4); e2.addSpeaker(s5);
        e3.addSpeaker(s6); e3.addSpeaker(s7);
        e4.addSpeaker(s8); e4.addSpeaker(s9);
        e5.addSpeaker(s10);
        e6.addSpeaker(s1); e6.addSpeaker(s3);
        e7.addSpeaker(s2); e7.addSpeaker(s4); e7.addSpeaker(s6);
        e8.addSpeaker(s5);
        e9.addSpeaker(s7); e9.addSpeaker(s8);
        e10.addSpeaker(s9);
        e11.addSpeaker(s10); e11.addSpeaker(s1);
        e12.addSpeaker(s2); e12.addSpeaker(s3);
        e13.addSpeaker(s4); e13.addSpeaker(s5);
        e14.addSpeaker(s6); e14.addSpeaker(s7); e14.addSpeaker(s8);
        e15.addSpeaker(s9); e15.addSpeaker(s10);
        e16.addSpeaker(s9); e16.addSpeaker(s10);
        
        var adminUser = MyUser.builder()
        		.username("admin@example.com")
        		.role(ADMIN)
        		.password(encoder.encode("kaas")).build();
        
        var regularUser = MyUser.builder()
        		.username("user@example.com")
        		.role(USER)
        		.password(encoder.encode("kaas")).build();
        
        locationRepository.saveAll(Arrays.asList(l1, l2, l3, l4, l5));
        speakerRepository.saveAll(Arrays.asList(s1, s2, s3, s4, s5, s6, s7, s8, s9, s10));
        eventRepository.saveAll(Arrays.asList(e1, e2, e3, e4, e5, e6, e7, e8, e9, e10, e11, e12, e13, e14, e15));
        
        regularUser.addFavoriteEvent(e1);
        regularUser.addFavoriteEvent(e2);
        regularUser.addFavoriteEvent(e5);
        
        List<MyUser> userList = Arrays.asList(adminUser, regularUser);
        userRepository.saveAll(userList);
	}
}
