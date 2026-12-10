package pl.edu.pwr.warcaby.model;

/**
 * Wzorzec Factory Method — interfejs fabryki tworzącej planszę z rozstawieniem początkowym.
 */
public interface BoardFactory {
    Board createInitialBoard();
}
