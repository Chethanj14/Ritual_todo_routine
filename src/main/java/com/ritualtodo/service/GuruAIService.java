package com.ritualtodo.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class GuruAIService {

    private static final List<String> QUOTES = List.of(
        "🌿 \"Start before you feel ready ⚡\"",
        "🔥 \"Discipline is choosing between what you want now and what you want most.\"",
        "✨ \"Small steps every day lead to big results.\"",
        "🌟 \"Your future self is watching — make them proud.\"",
        "💪 \"Consistency beats perfection every time.\""
    );

    // Keyword-based response map for the chatbot
    private static final List<Map.Entry<String[], String>> RESPONSES = List.of(
        Map.entry(new String[]{"motivat", "inspire", "encourage"}, "🔥 You have everything it takes! Every expert was once a beginner. Take one small step today and build momentum. You've got this! 💪"),
        Map.entry(new String[]{"morning", "wake", "early"}, "🌅 The morning is your superpower! Try waking up 30 minutes earlier each week. Start with drinking water, then a 5-minute stretch. Small wins build big habits."),
        Map.entry(new String[]{"study", "learn", "focus"}, "📚 For deep focus, try the Pomodoro technique: 25 minutes of focused study, then a 5-minute break. Remove distractions, put your phone away, and tell yourself: 'Just 25 minutes.' You'll be amazed!"),
        Map.entry(new String[]{"exercise", "workout", "yoga", "fitness"}, "🏃 Movement is medicine! Even 10 minutes of exercise boosts your mood and energy for hours. Start small — a short walk, 10 pushups, or 5 minutes of yoga. Consistency beats intensity!"),
        Map.entry(new String[]{"tired", "lazy", "procrastinat", "stuck"}, "😴 Feeling stuck is normal! Try the 2-minute rule: if a task takes less than 2 minutes, do it NOW. For bigger tasks, just start — even badly. Action creates motivation, not the other way around."),
        Map.entry(new String[]{"plan", "schedule", "organiz", "routine"}, "📋 Great planning tip: Write your top 3 tasks for tomorrow before you sleep tonight. Use your Morning, Afternoon, Evening, and Night sections here to spread tasks wisely. A planned day is a productive day!"),
        Map.entry(new String[]{"stress", "anxious", "overwhelm", "pressure"}, "🧘 Take a deep breath. When overwhelmed, break everything into tiny steps. Focus only on the very next action. You don't have to do everything — just the next thing. One step at a time."),
        Map.entry(new String[]{"sleep", "night", "rest"}, "🌙 Quality sleep is your secret weapon! Aim for 7-8 hours. Avoid screens 30 minutes before bed. A good night routine — light reading, reflection, planning tomorrow — sets you up for success."),
        Map.entry(new String[]{"goal", "target", "achieve", "success"}, "🎯 Set SMART goals: Specific, Measurable, Achievable, Relevant, Time-bound. Break big goals into weekly and daily tasks. Track your progress here in the Daily Success section. Celebrate small wins!"),
        Map.entry(new String[]{"habit", "consistent", "discipline", "routine"}, "⚡ Habits are built through repetition, not willpower. Attach new habits to existing ones — after brushing teeth, meditate for 2 minutes. After lunch, review your tasks. Small anchors create powerful routines!"),
        Map.entry(new String[]{"hello", "hi", "hey", "namaste"}, "👋 Hello! I'm Guru AI, your personal productivity coach. I'm here to help you plan your day, stay motivated, and build powerful habits. What would you like help with today?"),
        Map.entry(new String[]{"thank", "thanks", "great", "awesome"}, "😊 You're welcome! Remember, every day is a new opportunity to grow. Keep showing up, keep pushing forward. I believe in you! 🌟"),
        Map.entry(new String[]{"help", "what can you", "how"}, "🤖 I can help you with:\n• 📋 Task planning & scheduling\n• 💪 Motivation & encouragement\n• 📚 Study tips & focus techniques\n• 🏃 Exercise & wellness advice\n• 🎯 Goal setting strategies\n• 😴 Dealing with procrastination\n\nJust ask me anything!")
    );

    private final Random random = new Random();

    /**
     * Guru AI insight based on completion rate.
     */
    public String getInsight(double completionRate) {
        if (completionRate < 0.33) {
            return "Start small, consistency matters";
        } else if (completionRate < 0.66) {
            return "Good progress, keep pushing";
        } else if (completionRate < 0.90) {
            return "You are consistent, keep going";
        } else {
            return "Excellent discipline!";
        }
    }

    /** Returns a random motivational quote for the dashboard. */
    public String getMotivationalQuote() {
        return QUOTES.get(random.nextInt(QUOTES.size()));
    }

    /**
     * Chat response based on user message keywords.
     * Acts like a teacher/coach helping with task planning and motivation.
     */
    public String chat(String userMessage) {
        if (userMessage == null || userMessage.isBlank()) {
            return "Please ask me something! I'm here to help you plan your day and stay motivated. 😊";
        }

        String lower = userMessage.toLowerCase();

        for (Map.Entry<String[], String> entry : RESPONSES) {
            for (String keyword : entry.getKey()) {
                if (lower.contains(keyword)) {
                    return entry.getValue();
                }
            }
        }

        // Default encouraging response
        return "🧘 That's a great question! Here's my advice: Break your challenge into small, manageable steps. Focus on progress, not perfection. Add it as a task in your ritual section and tackle it one day at a time. You're already doing great by asking for help! 💫";
    }
}
