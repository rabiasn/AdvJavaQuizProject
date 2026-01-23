package com.quizsystem.service;

import com.quizsystem.entity.QuizEntity;
import com.quizsystem.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    public List<QuizEntity> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public QuizEntity getQuizById(Long id) {
        return quizRepository.findById(id).orElse(null);
    }

    public void saveQuiz(QuizEntity quiz) {
        quizRepository.save(quiz);
    }

    @Async
    public CompletableFuture<List<QuizEntity>> loadQuizzesConcurrently() {
        try {
            System.out.println( Thread.currentThread().getName());
            Thread.sleep(2000);

            List<QuizEntity> quizzes = quizRepository.findAll();
            return CompletableFuture.completedFuture(quizzes);
        } catch (InterruptedException e) {

            return CompletableFuture.completedFuture(null);
        }
    }

    public void saveQuizFromPojo(com.quizsystem.IQuiz<String> pojoQuiz) {
        QuizEntity quizEntity = new QuizEntity();
        quizEntity.setTitle(pojoQuiz.getTitle());

        for (com.quizsystem.IQuestion<String> q : pojoQuiz.getQuestions()) {
            com.quizsystem.entity.QuestionEntity qEntity = new com.quizsystem.entity.QuestionEntity();
            qEntity.setText(q.getText());

            for (com.quizsystem.IAnswer<String> a : q.getAnswers()) {
                com.quizsystem.entity.AnswerEntity aEntity = new com.quizsystem.entity.AnswerEntity();
                aEntity.setText(a.getText());
                aEntity.setCorrect(a.isCorrect());
                qEntity.addAnswer(aEntity);
            }
            quizEntity.addQuestion(qEntity);
        }
        saveQuiz(quizEntity);
    }
}