package triviagame;

public class Answer {
	
	public static boolean isCorrect(Question question, int selectedIndex) {
	    return selectedIndex == question.getCorrectAnswerIndex();
	}
	
	}
