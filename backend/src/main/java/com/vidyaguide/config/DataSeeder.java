package com.vidyaguide.config;

import com.vidyaguide.entity.Skill;
import com.vidyaguide.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public DataSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        List<Skill> seeds = List.of(
                skill("Java", "PROGRAMMING", "Object-oriented programming language"),
                skill("Spring Boot", "FRAMEWORK", "Java enterprise web and microservices framework"),
                skill("Python", "PROGRAMMING", "General-purpose and data science language"),
                skill("JavaScript", "PROGRAMMING", "Core web programming language"),
                skill("TypeScript", "PROGRAMMING", "Typed superset of JavaScript"),
                skill("React.js", "FRAMEWORK", "Frontend UI library"),
                skill("HTML5", "FRONTEND", "Semantic web markup"),
                skill("CSS3", "FRONTEND", "Styling and responsive layouts"),
                skill("Tailwind CSS", "FRONTEND", "Utility-first CSS framework"),
                skill("MySQL", "DATABASE", "Relational database management system"),
                skill("PostgreSQL", "DATABASE", "Advanced open-source relational database"),
                skill("Docker", "DEVOPS", "Containerization platform"),
                skill("Kubernetes", "DEVOPS", "Container orchestration"),
                skill("AWS", "CLOUD", "Amazon Web Services cloud platform"),
                skill("Git", "TOOLS", "Distributed version control"),
                skill("REST APIs", "BACKEND", "RESTful web service design"),
                skill("Spring Security", "SECURITY", "Authentication and authorization framework"),
                skill("JWT", "SECURITY", "JSON Web Token authentication"),
                skill("Machine Learning", "DATA_AI", "Supervised and unsupervised learning"),
                skill("Deep Learning", "DATA_AI", "Neural networks and deep architectures"),
                skill("SQL", "DATABASE", "Structured Query Language"),
                skill("Figma", "DESIGN", "UI/UX design and prototyping"),
                skill("Cybersecurity Fundamentals", "SECURITY", "Network and application security basics"),
                skill("Data Structures & Algorithms", "CS_CORE", "Core problem solving and algorithmic efficiency")
        );
        skillRepository.saveAll(seeds);
    }

    private Skill skill(String name, String category, String description) {
        Skill s = new Skill();
        s.setName(name);
        s.setCategory(category);
        s.setDescription(description);
        return s;
    }
}
