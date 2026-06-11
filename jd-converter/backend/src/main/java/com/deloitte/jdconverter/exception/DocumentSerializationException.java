package com.deloitte.jdconverter.exception;

/**
 * Thrown when the fully-built {@code XWPFDocument} cannot be serialized
 * to a byte array via {@code doc.write(outputStream)}.
 *
 * <p>Serialization is the final step in document generation. If it fails,
 * the document was constructed successfully in memory but cannot be returned
 * to the caller. This is always an HTTP 500 — there is nothing the client
 * can do differently to fix it.
 *
 * <h3>Root causes</h3>
 * <ul>
 *   <li>{@code IOException} from Apache POI's ZIP/OOXML packaging layer.</li>
 *   <li>Out-of-memory error during final XML serialization of a very large document.</li>
 *   <li>Corrupt internal state (e.g. a relationship ID collision) detected only at write time.</li>
 * </ul>
 */
public class DocumentSerializationException extends JdGenerationException {

    public DocumentSerializationException(Throwable cause) {
        super("DOCUMENT_SERIALIZATION_FAILED",
                "Failed to serialize the generated DOCX to bytes: " + cause.getMessage(),
                cause);
    }
}