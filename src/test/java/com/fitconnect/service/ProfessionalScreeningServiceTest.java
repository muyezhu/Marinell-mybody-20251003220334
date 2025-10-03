package com.fitconnect.service;

import com.fitconnect.MockTestProfile;
import com.fitconnect.entity.Professional;
import com.fitconnect.entity.ProfessionalDocument;
import com.fitconnect.entity.ProfileStatus;
import com.fitconnect.entity.Skill;
import com.fitconnect.llm.MockProfessionalProfileAnalyzer;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestProfile(MockTestProfile.class)
public class ProfessionalScreeningServiceTest {

    @Inject
    ProfessionalScreeningService screeningService;

    private Professional testProfessional;
    private Path tempFile;

    @BeforeEach
    @Transactional
    void setUp() throws IOException {
        ProfessionalDocument.deleteAll();
        Professional.deleteAll();
        Skill.deleteAll();

        testProfessional = new Professional();
        testProfessional.setName("Dr. Fit");
        testProfessional.setEmail("drfit-" + System.currentTimeMillis() + "@example.com");
        testProfessional.setPassword("securepassword");
        testProfessional.profession = "Fitness Guru";
        testProfessional.yearsOfExperience = 10;
        testProfessional.qualifications = "PhD in Kinesiology, Certified Super Trainer";
        testProfessional.aboutYou = "Dedicated to making the world fitter, one person at a time.";
        testProfessional.profileStatus = ProfileStatus.PENDING_VERIFICATION;

        tempFile = Files.createTempFile("testDoc", ".txt");
        Files.writeString(tempFile, "This is sample document content.");

        ProfessionalDocument doc = new ProfessionalDocument();
        doc.setProfessional(testProfessional);
        doc.setFileName(tempFile.getFileName().toString());
        doc.setFileType("text/plain");
        doc.setStoragePath(tempFile.toString());

        List<ProfessionalDocument> docs = new ArrayList<>();
        docs.add(doc);
        testProfessional.documents = docs;

        testProfessional.persist();
    }

    @Test
    @Transactional
    public void testScreenProfessionalProfile_Success() {
        screeningService.screenProfessionalProfile(testProfessional.id);

        Professional screenedProfessional = Professional.findById(testProfessional.id);
        assertNotNull(screenedProfessional);
        assertEquals(MockProfessionalProfileAnalyzer.MOCK_SUMMARY, screenedProfessional.summarizedSkills);
        assertNotNull(screenedProfessional.skills);
        assertEquals(3, screenedProfessional.skills.size());
        assertTrue(screenedProfessional.skills.stream().anyMatch(s -> s.name.equals("Kinesiology")));
        assertTrue(screenedProfessional.skills.stream().anyMatch(s -> s.name.equals("Super Training")));
        assertTrue(screenedProfessional.skills.stream().anyMatch(s -> s.name.equals("Wellness Coaching")));

        Skill s = Skill.find("name", "Kinesiology").firstResult();
        assertNotNull(s);
    }
}