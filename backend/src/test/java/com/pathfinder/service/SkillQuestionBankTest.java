package com.pathfinder.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillQuestionBankTest {
    private final SkillQuestionBank bank = new SkillQuestionBank();

    @Test void returnsFourValidQuestionsForEachSkill() {
        for (String skill : new String[]{"HTML", "JavaScript", "Java", "SQL", "Excel", "Python", "Cyber Security"}) {
            var questions = bank.questions(skill);
            assertEquals(4, questions.size());
            questions.forEach(question -> {
                assertEquals(4, question.options().size());
                assertTrue(question.correctIndex() >= 0 && question.correctIndex() < question.options().size());
            });
        }
    }

    @Test void subjectsDoNotReceiveTheSameQuiz() {
        assertNotEquals(bank.questions("Excel Basics"), bank.questions("SQL Basics"));
    }
}
