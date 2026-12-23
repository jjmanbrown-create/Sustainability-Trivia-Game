package triviagame;

public enum DifficultyLevel {
	
	EASY(3),
	MEDIUM(2),
	HARD(1);
	
	//Number of lives assigned by the difficulty
	private int lives;
	
	//Initializing lives
	DifficultyLevel(int lives){
		this.lives = lives;
	}
	
	//Returning the number of lives for the difficulty
	public int getLives() {
		return lives;
	}

}
