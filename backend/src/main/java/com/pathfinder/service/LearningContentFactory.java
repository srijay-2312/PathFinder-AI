package com.pathfinder.service;

import com.pathfinder.dto.RoadmapDtos.GeneratedLesson;
import com.pathfinder.dto.RoadmapDtos.LessonView;
import com.pathfinder.dto.RoadmapDtos.ResourceView;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class LearningContentFactory {
    public List<LessonView> lessons(String skill, List<String> objectives, List<GeneratedLesson> generated) {
        if (generated != null && generated.size() >= 2) {
            return generated.stream().filter(item -> item != null && text(item.title())).map(item -> new LessonView(
                    item.title(), safe(item.explanation(), "Understand the idea and explain why it matters."),
                    safe(item.example(), "Create a small example that demonstrates the concept."),
                    safe(item.practiceTask(), "Apply the concept independently and record the result."))).toList();
        }
        List<String> source = objectives == null || objectives.isEmpty()
                ? List.of("Understand the foundations", "Apply the core workflow", "Build practical evidence") : objectives;
        List<LessonView> lessons = new ArrayList<>();
        for (String objective : source) {
            lessons.add(new LessonView(objective,
                    "Learn how " + objective.toLowerCase(Locale.ROOT) + " supports practical work in " + skill + ". Focus on the vocabulary, process, common mistakes, and the reason behind each decision.",
                    "Create a small " + skill + " example, annotate the important decisions, and test the expected result.",
                    "Complete one guided example and one independent variation, then explain what changed and why."));
        }
        return lessons;
    }

    public List<ResourceView> resources(String skill) {
        String key = skill == null ? "" : skill.toLowerCase(Locale.ROOT);
        if (key.contains("html") || key.contains("css") || key.contains("javascript") || key.contains("accessibility"))
            return List.of(resource("MDN Web Docs", "Documentation", "https://developer.mozilla.org/", "Mozilla"), resource("web.dev Learn", "Guided course", "https://web.dev/learn/", "Google"));
        if (key.contains("react"))
            return List.of(resource("React Learn", "Official course", "https://react.dev/learn", "React"), resource("MDN JavaScript Guide", "Documentation", "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide", "Mozilla"));
        if (key.contains("spring"))
            return List.of(resource("Spring Guides", "Official tutorials", "https://spring.io/guides", "Spring"), resource("Spring Boot Reference", "Documentation", "https://docs.spring.io/spring-boot/documentation.html", "Spring"));
        if (key.contains("java"))
            return List.of(resource("dev.java Learn", "Official course", "https://dev.java/learn/", "Oracle"), resource("Java API Documentation", "Reference", "https://docs.oracle.com/en/java/javase/", "Oracle"));
        if (key.contains("sql") || key.contains("mysql") || key.contains("database"))
            return List.of(resource("MySQL Tutorial", "Official tutorial", "https://dev.mysql.com/doc/refman/8.0/en/tutorial.html", "Oracle"), resource("PostgreSQL Tutorial", "Documentation", "https://www.postgresql.org/docs/current/tutorial.html", "PostgreSQL"));
        if (key.contains("excel"))
            return List.of(resource("Excel help & learning", "Official course", "https://support.microsoft.com/en-us/excel", "Microsoft"), resource("Microsoft Learn", "Learning platform", "https://learn.microsoft.com/training/", "Microsoft"));
        if (key.contains("python") || key.contains("data cleaning") || key.contains("data analysis"))
            return List.of(resource("Python Tutorial", "Official tutorial", "https://docs.python.org/3/tutorial/", "Python Software Foundation"), resource("pandas User Guide", "Documentation", "https://pandas.pydata.org/docs/user_guide/index.html", "pandas"));
        if (key.contains("statistics") || key.contains("machine learning") || key.contains("deep learning"))
            return List.of(resource("Machine Learning Crash Course", "Guided course", "https://developers.google.com/machine-learning/crash-course", "Google"), resource("Khan Academy Statistics", "Course", "https://www.khanacademy.org/math/statistics-probability", "Khan Academy"));
        if (key.contains("linux"))
            return List.of(resource("Introduction to Linux", "Course", "https://training.linuxfoundation.org/training/introduction-to-linux/", "Linux Foundation"), resource("GNU Manuals", "Documentation", "https://www.gnu.org/manual/manual.html", "GNU"));
        if (key.contains("network"))
            return List.of(resource("Networking Basics", "Course", "https://skillsforall.com/course/networking-basics", "Cisco"), resource("Cloudflare Learning Center", "Reference", "https://www.cloudflare.com/learning/network-layer/what-is-a-computer-network/", "Cloudflare"));
        if (key.contains("security") || key.contains("siem") || key.contains("authentication"))
            return List.of(resource("OWASP Web Security Testing Guide", "Guide", "https://owasp.org/www-project-web-security-testing-guide/", "OWASP"), resource("NIST Cybersecurity Framework", "Framework", "https://www.nist.gov/cyberframework", "NIST"));
        if (key.contains("git"))
            return List.of(resource("Pro Git", "Open book", "https://git-scm.com/book/en/v2", "Git"), resource("GitHub Skills", "Interactive course", "https://skills.github.com/", "GitHub"));
        return List.of(resource("Khan Academy", "Learning platform", "https://www.khanacademy.org/", "Khan Academy"), resource("MIT OpenCourseWare", "Open courses", "https://ocw.mit.edu/", "MIT"));
    }

    private ResourceView resource(String title, String type, String url, String provider) { return new ResourceView(title, type, url, provider); }
    private boolean text(String value) { return value != null && !value.isBlank(); }
    private String safe(String value, String fallback) { return text(value) ? value.trim() : fallback; }
}
