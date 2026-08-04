package com.jobportal.config;

import com.jobportal.model.*;
import com.jobportal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final JobSeekerProfileRepository seekerProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final SkillRepository skillRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           JobSeekerProfileRepository seekerProfileRepository,
                           RecruiterProfileRepository recruiterProfileRepository,
                           SkillRepository skillRepository,
                           JobRepository jobRepository,
                           ApplicationRepository applicationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.seekerProfileRepository = seekerProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.skillRepository = skillRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Data already initialized
        }

        System.out.println("🚀 Initializing Smart Job Portal Sample Data & Master Records...");

        // 1. Seed Master Skills
        Map<String, Skill> skillsMap = new HashMap<>();
        String[][] skillDefs = {
            {"Java", "Backend"}, {"Spring Boot", "Backend"}, {"Spring MVC", "Backend"},
            {"Hibernate", "Backend"}, {"MySQL", "Database"}, {"PostgreSQL", "Database"},
            {"REST API", "Backend"}, {"Docker", "DevOps"}, {"AWS", "Cloud"},
            {"Kubernetes", "DevOps"}, {"HTML5", "Frontend"}, {"CSS3", "Frontend"},
            {"JavaScript", "Frontend"}, {"React", "Frontend"}, {"Angular", "Frontend"},
            {"Python", "Data Science"}, {"Microservices", "Architecture"}
        };

        for (String[] def : skillDefs) {
            Skill s = skillRepository.save(new Skill(def[0], def[1]));
            skillsMap.put(def[0], s);
        }

        // 2. Create Admin Account
        User admin = new User("admin@jobportal.com", passwordEncoder.encode("admin123"), "System Administrator", "+1 800-555-0199", Role.ROLE_ADMIN);
        userRepository.save(admin);

        // 3. Create Recruiter Account 1 (TechCorp)
        User recruiter1 = new User("recruiter@techcorp.com", passwordEncoder.encode("recruiter123"), "David Miller", "+1 415-555-0123", Role.ROLE_RECRUITER);
        userRepository.save(recruiter1);

        RecruiterProfile recProfile1 = new RecruiterProfile(recruiter1, "TechCorp Global Solutions");
        recProfile1.setIndustry("Information Technology & Software");
        recProfile1.setWebsite("https://techcorp-example.com");
        recProfile1.setLocation("San Francisco, CA (Hybrid)");
        recProfile1.setDescription("Leading global software solutions provider pioneering enterprise cloud architectures and scalable microservices.");
        recProfile1.setContactDetails("hr@techcorp-example.com");
        recruiterProfileRepository.save(recProfile1);

        // Create Recruiter Account 2 (Innovate Digital)
        User recruiter2 = new User("hr@innovate.com", passwordEncoder.encode("recruiter123"), "Elena Rostova", "+1 212-555-0188", Role.ROLE_RECRUITER);
        userRepository.save(recruiter2);

        RecruiterProfile recProfile2 = new RecruiterProfile(recruiter2, "Innovate Digital Labs");
        recProfile2.setIndustry("Digital Media & Cloud Platform");
        recProfile2.setWebsite("https://innovate-labs.io");
        recProfile2.setLocation("New York, NY (Remote)");
        recProfile2.setDescription("Fast-paced digital innovation studio crafting cutting-edge web applications.");
        recProfile2.setContactDetails("careers@innovate-labs.io");
        recruiterProfileRepository.save(recProfile2);

        // 4. Create Job Seeker Account 1 (Alex Johnson - Backend Developer)
        User seeker1 = new User("seeker@gmail.com", passwordEncoder.encode("seeker123"), "Alex Johnson", "+1 555-014-8899", Role.ROLE_JOB_SEEKER);
        userRepository.save(seeker1);

        JobSeekerProfile seekerProfile1 = new JobSeekerProfile(seeker1);
        seekerProfile1.setLocation("San Jose, CA");
        seekerProfile1.setExperienceYears(4);
        seekerProfile1.setDateOfBirth("1996-08-14");
        seekerProfile1.setGender("Male");
        seekerProfile1.setEducation("B.S. in Computer Science, Stanford University");
        seekerProfile1.setSummary("Senior Java & Spring Boot developer with 4+ years experience designing high-throughput REST APIs, relational MySQL schemas, and microservice architectures.");
        seekerProfile1.setCertifications("Oracle Certified Professional Java SE 17, AWS Certified Solutions Architect");
        seekerProfile1.setLinkedIn("https://linkedin.com/in/alex-johnson-dev");
        seekerProfile1.setGitHub("https://github.com/alexjohnson-code");
        seekerProfile1.setResumeUrl("alex_johnson_resume.pdf");

        Set<Skill> seeker1Skills = new HashSet<>();
        seeker1Skills.add(skillsMap.get("Java"));
        seeker1Skills.add(skillsMap.get("Spring Boot"));
        seeker1Skills.add(skillsMap.get("MySQL"));
        seeker1Skills.add(skillsMap.get("REST API"));
        seeker1Skills.add(skillsMap.get("Docker"));
        seekerProfile1.setSkills(seeker1Skills);
        seekerProfileRepository.save(seekerProfile1);

        // Create Job Seeker Account 2 (Sarah Jenkins - Frontend Developer)
        User seeker2 = new User("sarah@gmail.com", passwordEncoder.encode("seeker123"), "Sarah Jenkins", "+1 555-019-2233", Role.ROLE_JOB_SEEKER);
        userRepository.save(seeker2);

        JobSeekerProfile seekerProfile2 = new JobSeekerProfile(seeker2);
        seekerProfile2.setLocation("Austin, TX");
        seekerProfile2.setExperienceYears(3);
        seekerProfile2.setEducation("B.A. in Interactive Design & Computer Science, UT Austin");
        seekerProfile2.setSummary("Creative Frontend Developer specializing in React, Bootstrap 5, modern CSS animations, and ultra-responsive web interfaces.");
        seekerProfile2.setSkills(new HashSet<>(Arrays.asList(skillsMap.get("HTML5"), skillsMap.get("CSS3"), skillsMap.get("JavaScript"), skillsMap.get("React"))));
        seekerProfileRepository.save(seekerProfile2);

        // 5. Create Sample Job Postings
        Job job1 = new Job();
        job1.setRecruiter(recruiter1);
        job1.setTitle("Senior Java & Spring Boot Engineer");
        job1.setCompanyName("TechCorp Global Solutions");
        job1.setLocation("San Francisco, CA (Hybrid)");
        job1.setSalaryRange("$130,000 - $165,000 / yr");
        job1.setMinExperience(3);
        job1.setJobType("Full-time");
        job1.setOpenings(3);
        job1.setDeadline("2026-09-30");
        job1.setDescription("We are seeking an experienced Senior Java Developer to join our Cloud Infrastructure group. You will architect distributed REST microservices using Spring Boot, Hibernate, MySQL, and Docker.");
        job1.setRequiredSkills(new HashSet<>(Arrays.asList(
                skillsMap.get("Java"), skillsMap.get("Spring Boot"), skillsMap.get("MySQL"),
                skillsMap.get("REST API"), skillsMap.get("Docker"), skillsMap.get("AWS")
        )));
        job1 = jobRepository.save(job1);

        Job job2 = new Job();
        job2.setRecruiter(recruiter1);
        job2.setTitle("Full Stack Software Engineer");
        job2.setCompanyName("TechCorp Global Solutions");
        job2.setLocation("Remote");
        job2.setSalaryRange("$110,000 - $140,000 / yr");
        job2.setMinExperience(2);
        job2.setJobType("Remote");
        job2.setOpenings(2);
        job2.setDeadline("2026-08-31");
        job2.setDescription("Build end-to-end cloud features using Java Spring Boot backends coupled with modern JavaScript/React frontends.");
        job2.setRequiredSkills(new HashSet<>(Arrays.asList(
                skillsMap.get("Java"), skillsMap.get("Spring Boot"), skillsMap.get("JavaScript"),
                skillsMap.get("React"), skillsMap.get("MySQL")
        )));
        job2 = jobRepository.save(job2);

        Job job3 = new Job();
        job3.setRecruiter(recruiter2);
        job3.setTitle("Lead UI/UX Frontend Engineer");
        job3.setCompanyName("Innovate Digital Labs");
        job3.setLocation("New York, NY");
        job3.setSalaryRange("$125,000 - $150,000 / yr");
        job3.setMinExperience(3);
        job3.setJobType("Full-time");
        job3.setOpenings(1);
        job3.setDeadline("2026-09-15");
        job3.setDescription("Craft sleek, glassmorphic UI dashboards and dynamic user experiences with HTML5, Bootstrap 5, modern JavaScript, and React.");
        job3.setRequiredSkills(new HashSet<>(Arrays.asList(
                skillsMap.get("HTML5"), skillsMap.get("CSS3"), skillsMap.get("JavaScript"),
                skillsMap.get("React")
        )));
        job3 = jobRepository.save(job3);

        // 6. Create Initial Applications
        Application app1 = new Application();
        app1.setJob(job1);
        app1.setJobSeeker(seeker1);
        app1.setResumeUrl("alex_johnson_resume.pdf");
        app1.setCoverLetter("I have over 4 years of hands-on Java & Spring Boot experience building secure microservices and optimizing MySQL databases.");
        app1.setStatus("SHORTLISTED");
        app1.setMatchScore(85.0);
        applicationRepository.save(app1);

        Application app2 = new Application();
        app2.setJob(job3);
        app2.setJobSeeker(seeker2);
        app2.setResumeUrl("sarah_jenkins_portfolio.pdf");
        app2.setCoverLetter("Passionate frontend developer eager to design next-gen web applications.");
        app2.setStatus("APPLIED");
        app2.setMatchScore(100.0);
        applicationRepository.save(app2);

        System.out.println("✅ Sample data initialized successfully!");
        System.out.println("   - Admin: admin@jobportal.com / admin123");
        System.out.println("   - Recruiter: recruiter@techcorp.com / recruiter123");
        System.out.println("   - Job Seeker: seeker@gmail.com / seeker123");
    }
}
