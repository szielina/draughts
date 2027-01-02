package sz.warcaby.engine;

abstract class Ocena {

	// > 0 lepiej dla białych, < 0 dla czarnych
	abstract int ocen(Pozycja pozycja);
}