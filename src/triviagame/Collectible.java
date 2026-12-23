package triviagame;

public class Collectible {
	private int row;
	private int column;
	private boolean collected;
	private Question question;
	
	public Collectible(int row, int column, Question question)
	{
		this.row = row;
		this.column = column;
		this.collected = false;
		this.question = question;
		
	}
	
	public int getRow() 
	{
		return row;
	}
	
	public int getColumn()
	{
		return column;
	}
	
	public void collect()
	{
		collected = true;
		
	}
	
	public boolean isCollected()
	{
		return collected;
	}
	public Question getQuestion()
	{
		return question;
	}
}

