package triviagame;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Enemy {
	
	private ImageView view;

	public Enemy() {
		
		Image car = new Image(getClass().getResource("/game1/assets/car.png").toExternalForm());
		
		view = new ImageView(car);
		
		view.setFitWidth(60);
		view.setFitHeight(60);
		view.setPreserveRatio(true);
        view.setSmooth(false);
	}

	public ImageView getView() {
		return view;
	}
}