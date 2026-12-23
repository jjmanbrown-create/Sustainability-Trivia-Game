package triviagame;

public class Question {
	private String topic;
	private String questionText;
	private String[] choices;
	private int correctAnswerIndex;
	private QuestionType type;
	private String explanation;
	//need code game code(jalen to display it, so ingore for now)
	
	public Question(String topic, String questionText, String [] choices,
			int correctAnswerIndex, QuestionType type, String explanation)
	{
		this.topic = topic;
		this.questionText = questionText;
		this.choices = choices;
		this.correctAnswerIndex = correctAnswerIndex;
		this.type = type;
		this.explanation = explanation;
		
	}
	
	public String getTopic() 
	{
		return topic;
	}
	
	public String[] getChoices()
	{
		return choices;
	}
	
	public int getCorrectAnswerIndex() 
	{
		return correctAnswerIndex;
	}
	
	public QuestionType getType()
	{
		return type;
	}
	
	public String getExplanation()
	{
		return explanation;
	}
	public String getQuestionText() 
	
	{
		return questionText;
	}
	
}
