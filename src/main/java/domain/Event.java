package domain;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import validator.ValidBeamerCheck;
import validator.ValidDate;
import validator.ValidSpeakers;

@Entity
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
@Getter
@Setter
@ValidBeamerCheck
@JsonPropertyOrder({
    "id", "name", "description", "speakers", "date", "time",
    "topic", "price", "locationcode", "beamercode", "beamercheck",
    "imageName", "image"
})
public class Event implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter(AccessLevel.NONE)
    private long id;

	@NotBlank(message = "{validation.name.NotBlank.message}")
	@Pattern(regexp = "^[A-Za-z].*", message = "{validation.name.Pattern.message}")
	private String name;
	
	@Size(max = 1000, message = "{validation.description.Size.message}")
	@Column(length = 1000)
	private String description;
	
	@ManyToMany
	@Size(min = 1, max = 3, message = "{validation.speakers.Size.message}")
	@ValidSpeakers
	private List<Speaker> speakers = new ArrayList<>();
	
	@ManyToOne
	@NotNull(message = "{validation.location.NotNull.message}")
	@JoinColumn(name = "locationcode")
	@JsonProperty("locationcode")
	private Location location;
	
	@NotNull(message = "{validation.date.NotNull.message}")
	@ValidDate(earliestDate="2025-06-18", latestDate="2025-06-21")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonDeserialize(using = LocalDateDeserializer.class)
	private LocalDate date;
	
	@NotNull(message = "{validation.time.NotNull.message}")
	@DateTimeFormat(pattern = "HH:mm")
	@JsonSerialize(using = LocalTimeSerializer.class)
	@JsonDeserialize(using = LocalTimeDeserializer.class)
	private LocalTime time;
	
	private String beamercode;
	
	@Min(value = 0, message = "{validation.beamercheck.Min.message}")
	@Max(value = 99, message = "{validation.beamercheck.Max.message}")
	private int beamercheck;
	
	@NotNull(message = "{validation.price.NotNull.message}")
	@NumberFormat(pattern="#0.00")
	@DecimalMin(value = "9.99", inclusive = true, message = "{validation.price.DecimalMin.message}")
	@DecimalMax(value = "100.00", inclusive = false, message = "{validation.price.DecimalMax.message}")
	private Double price;
	
	@NotNull(message = "{validation.topic.NotNull.message}")
	@Enumerated(EnumType.STRING)
	private Topic topic;
	
	@Lob
    @Basic(fetch = FetchType.LAZY)
	@JsonIgnore
    private byte[] image;
    private String imageName;
	
	public Event(String name, Location location, LocalDate date, LocalTime time, String beamercode, int beamercheck, double price, Topic topic) {
        this.name = name;
        this.location = location;
        this.date = date;
        this.time = time;
        this.beamercode = beamercode;
        this.beamercheck = beamercheck;
        this.price = price;
        this.topic = topic;
        
        changeImage("static/images/placeholder.jpg", "placeholder.jpg");
    }
    
    public void addSpeaker(Speaker speaker) {
    	if (speakers.size() < 3)
    		speakers.add(speaker);
    }

    public void removeSpeaker(Speaker speaker) {
    	speakers.remove(speaker);
    }
    
    public String getShortDescription() {
    	if (description == null) return "";
        int maxLength = 100;
        if (description.length() <= maxLength) return description;
        return description.substring(0, maxLength) + "...";
    }
    
    public void setImage(MultipartFile image) throws IOException {
        if (!image.isEmpty()) {
            this.image = image.getBytes();
            this.imageName = image.getOriginalFilename();
        } else {
            changeImage("static/images/placeholder.jpg", "placeholder.jpg");
        }
    }
    
    // Used for instantiating images in init
    public void changeImage(String location, String fileName) {
		try {
            InputStream input = getClass().getClassLoader().getResourceAsStream(location);
            if (input != null) {
                this.image = input.readAllBytes();
                this.imageName = fileName;
            } else {
                throw new IOException("Image could not be found");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
}
