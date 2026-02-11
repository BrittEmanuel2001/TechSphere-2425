package domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Topic {
	AI("AI", "🤖 AI"),
	CYBER_SECURITY("Cybersecurity", "🔒 Cybersecurity"),
	DEVOPS("DevOps", "🚀 DevOps"),
	BLOCKCHAIN("Blockchain", "🔗 Blockchain"),
    INTERNET_OF_THINGS("Internet of Things", "🌐 Internet of Things"),
    BIG_DATA("Big Data", "📊 Big Data"),
    UI_UX_DESIGN("UI/UX Design", "🎨 UI/UX Design");
    
    private final String topicDisplay;
    private final String topicEmojiDisplay;
}
