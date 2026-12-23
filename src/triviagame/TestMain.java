package triviagame;

import java.util.ArrayList;

public class TestMain {

    public static void main(String[] args) {

        ArrayList<Question> questions = QuestionBank.createQuestions();

        System.out.println("Total questions: " + questions.size());

        for (Question q : questions) {
            System.out.println(q.getTopic() + ": " + q.getQuestionText());
        }

    }
}
