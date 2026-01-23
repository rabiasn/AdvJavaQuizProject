package com.quizsystem.controller;

import com.quizsystem.entity.AnswerEntity;
import com.quizsystem.entity.QuestionEntity;
import com.quizsystem.entity.QuizEntity;
import com.quizsystem.service.QuizService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class QuizController {

    @Autowired
    private QuizService quizService;

    @GetMapping("/")
    public String viewHomePage(Model model) {
        model.addAttribute("listQuizzes", quizService.getAllQuizzes());
        return "index";
    }

    @GetMapping("/takeQuiz/{id}")
    public String takeQuiz(@PathVariable(value = "id") Long id, Model model) {
        QuizEntity quiz = quizService.getQuizById(id);
        model.addAttribute("quiz", quiz);
        return "quiz-view";
    }

    @PostMapping("/submitQuiz")
    public String submitQuiz(HttpServletRequest request, Model model) {
        int score = 0;
        int total = 0;

        java.util.Enumeration<String> params = request.getParameterNames();
        while (params.hasMoreElements()) {
            String paramName = params.nextElement();
            if (paramName.startsWith("q_")) {
                total++;
                String answerIdStr = request.getParameter(paramName);
                Long answerId = Long.parseLong(answerIdStr);

                boolean isCorrect = checkAnswerCorrectness(answerId);
                if (isCorrect) {
                    score++;
                }
            }
        }

        model.addAttribute("score", score);
        model.addAttribute("total", total);
        return "result";
    }

    private boolean checkAnswerCorrectness(Long answerId) {
        for (QuizEntity q : quizService.getAllQuizzes()) {
            for (QuestionEntity que : q.getQuestions()) {
                for (AnswerEntity ans : que.getAnswers()) {
                    if (ans.getId().equals(answerId) && ans.isCorrect()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @GetMapping("/showNewQuizForm")
    public String showNewQuizForm(Model model) {
        QuizEntity quiz = new QuizEntity();
        model.addAttribute("quiz", quiz);
        return "new_quiz";
    }

    @PostMapping("/saveQuiz")
    public String saveQuiz(@ModelAttribute("quiz") QuizEntity quiz) {
        quizService.saveQuiz(quiz);
        return "redirect:/";
    }

    @GetMapping("/addQuestion/{id}")
    public String showAddQuestionForm(@PathVariable(value = "id") Long id, Model model) {
        model.addAttribute("quizId", id);
        return "new_question";
    }

    @PostMapping("/saveQuestion")
    public String saveQuestion(@RequestParam("quizId") Long quizId,
            @RequestParam("questionText") String text,
            @RequestParam("answer1") String a1Text,
            @RequestParam("answer2") String a2Text,
            @RequestParam("answer3") String a3Text) {

        QuizEntity quiz = quizService.getQuizById(quizId);

        QuestionEntity question = new QuestionEntity();
        question.setText(text);

        AnswerEntity a1 = new AnswerEntity();
        a1.setText(a1Text);
        a1.setCorrect(true);
        AnswerEntity a2 = new AnswerEntity();
        a2.setText(a2Text);
        a2.setCorrect(false);
        AnswerEntity a3 = new AnswerEntity();
        a3.setText(a3Text);
        a3.setCorrect(false);

        question.addAnswer(a1);
        question.addAnswer(a2);
        question.addAnswer(a3);

        quiz.addQuestion(question);
        quizService.saveQuiz(quiz);

        return "redirect:/";
    }
}