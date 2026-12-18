package dev.bluestep.harness.relay;

/**
 * The relay registry is not one this artifact can serve: a manifest that does not parse, a classification that is not
 * complete, a document whose text does not hash to the hash the manifest pins. The registry fails closed: nothing of it
 * is served.
 */
public final class HarnessRelayRegistryException extends IllegalStateException {

	private static final long serialVersionUID = 1L;

	/**
	 * @param message what is wrong, naming the document or the manifest key
	 */
	public HarnessRelayRegistryException(String message) {
		super(message);
	}
}
