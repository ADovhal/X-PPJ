package exceptions;

public class InsufficientFundsException extends Exception{

    public double missing;
    public InsufficientFundsException(double missing) {
        super("Brak srodkow, brakuje: " + missing + " PLN");
        this.missing = missing;
    }

}
