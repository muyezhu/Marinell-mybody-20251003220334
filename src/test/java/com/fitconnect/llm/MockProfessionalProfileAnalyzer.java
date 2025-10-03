package com.fitconnect.llm;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@ApplicationScoped
@Alternative
public class MockProfessionalProfileAnalyzer implements ProfessionalProfileAnalyzer {

    public static final String MOCK_SUMMARY = "A highly experienced Fitness Guru with a PhD, specializing in training and wellness.";
    public static final String MOCK_SKILLS_LIST = "Kinesiology, Super Training, Wellness Coaching";

    @Override
    public String summarizeExpertiseAndSkills(String profileData, String documentTexts) {
        return MOCK_SUMMARY;
    }

    @Override
    public String extractSkillsList(String profileData, String documentTexts) {
        return MOCK_SKILLS_LIST;
    }
}