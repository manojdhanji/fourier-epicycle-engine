package com.math.fourier.model;

public interface Observable {
	void addObserver(Observer observer);
	void notifyObserver();
}
