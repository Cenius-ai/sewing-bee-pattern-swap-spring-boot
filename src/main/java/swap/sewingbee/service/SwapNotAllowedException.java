package swap.sewingbee.service;

/** A request that the swap rules refuse — carries a message safe to show the member. */
public class SwapNotAllowedException extends RuntimeException {

    public SwapNotAllowedException(String message) {
        super(message);
    }
}
