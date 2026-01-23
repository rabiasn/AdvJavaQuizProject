package com.quizsystem;

import com.quizsystem.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableAsync;

import javax.swing.*;

@SpringBootApplication
@EnableAsync
public class App implements CommandLineRunner {

    @Autowired
    private QuizService quizService;

    public static void main(String[] args) {
        // Prepare Spring Boot to allow Swing (headless=false)
        SpringApplicationBuilder builder = new SpringApplicationBuilder(App.class);
        builder.headless(false).run(args);
    }

    @Override
    public void run(String... args) throws Exception {
        IQuiz<String> quiz = new Quiz<>("General Knowledge");

        IQuestion<String> q1 = new Question<>("What is the capital of Türkiye?");
        q1.addAnswer(new Answer<>("Istanbul", false));
        q1.addAnswer(new Answer<>("Ankara", true));
        q1.addAnswer(new Answer<>("Izmir", false));

        IQuestion<String> q2 = new Question<>("2+2 = ?");
        q2.addAnswer(new Answer<>("5", false));
        q2.addAnswer(new Answer<>("4", true));
        q2.addAnswer(new Answer<>("2", false));

        IQuestion<String> q3 = new Question<>("Who is the founder of Türkiye?");
        q3.addAnswer(new Answer<>("Ismet Inonu", false));
        q3.addAnswer(new Answer<>("Mustafa Kemal Ataturk", true));
        q3.addAnswer(new Answer<>("Suleiman the Magnificent", false));

        quiz.addQuestion(q1);
        quiz.addQuestion(q2);
        quiz.addQuestion(q3);

        FileHandler.saveQuiz(quiz, "quiz.json");
        IQuiz<String> loadedQuiz = FileHandler.loadQuiz("quiz.json", String.class);

        if (loadedQuiz != null) {
            quizService.saveQuizFromPojo(loadedQuiz);
            System.out.println("Quiz saved to Database successfully!");
        }

        quizService.loadQuizzesConcurrently().thenAccept(quizzes -> {
            System.out.println("Loaded " + (quizzes != null ? quizzes.size() : 0) + " quizzes from DB concurrently.");
        });

        if (loadedQuiz != null) {
            System.out.println("Launching GUI...");
            SwingUtilities.invokeLater(() -> {
                new QuizGUI(loadedQuiz);
            });
        }

        System.out.println("Web server is running. Go to http://localhost:8080 to see the Thymeleaf UI.");
    }
}
