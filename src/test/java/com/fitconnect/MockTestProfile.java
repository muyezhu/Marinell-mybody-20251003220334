package com.fitconnect;

import com.fitconnect.llm.MockProfessionalProfileAnalyzer;
import com.fitconnect.llm.ProfessionalProfileAnalyzer;
import io.quarkus.test.junit.QuarkusTestProfile;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

public class MockTestProfile implements QuarkusTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
        return Collections.singletonMap("quarkus.langchain4j.openai.api-key", "dummy-key-for-test-profile");
    }

    @Override
    public Set<Class<?>> getEnabledAlternatives() {
        return Collections.singleton(MockProfessionalProfileAnalyzer.class);
    }
}