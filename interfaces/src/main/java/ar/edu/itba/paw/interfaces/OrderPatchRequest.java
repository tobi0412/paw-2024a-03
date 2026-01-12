package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Request object for patching an order.
 * Encapsulates all possible patch operations: status update, payment actions, and rating.
 */
public class OrderPatchRequest {
    private String status; // Status as string (will be validated and converted in service)
    private String paymentAction; // "UPLOAD_RECEIPT" or "REJECT_PAYMENT"
    private MultipartFile paymentReceiptImage;
    private Integer rating;
    private String comment;
    private String baseUrl;
    private Locale locale;

    public OrderPatchRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentAction() {
        return paymentAction;
    }

    public void setPaymentAction(String paymentAction) {
        this.paymentAction = paymentAction;
    }

    public MultipartFile getPaymentReceiptImage() {
        return paymentReceiptImage;
    }

    public void setPaymentReceiptImage(MultipartFile paymentReceiptImage) {
        this.paymentReceiptImage = paymentReceiptImage;
    }

    /**
     * Sets the payment receipt image from an InputStream.
     * Converts the InputStream to bytes and creates a MultipartFile.
     * This method handles the conversion logic internally.
     * 
     * @param imageInputStream InputStream containing the image data
     * @param multipartFileFactory Factory to create MultipartFile instances from bytes
     * @throws IOException if there's an error reading the InputStream
     */
    public void setPaymentReceiptImageFromInputStream(InputStream imageInputStream, MultipartFileFactory multipartFileFactory) throws IOException {
        if (imageInputStream != null) {
            byte[] bytes = readInputStream(imageInputStream);
            if (bytes.length > 0) {
                this.paymentReceiptImage = multipartFileFactory.createMultipartFile("file", "payment.jpg", "image/jpeg", bytes);
            }
        }
    }

    /**
     * Reads all bytes from an InputStream.
     * 
     * @param inputStream InputStream to read from
     * @return byte array containing all bytes from the stream
     * @throws IOException if there's an error reading the stream
     */
    private byte[] readInputStream(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    /**
     * Factory interface for creating MultipartFile instances.
     * This allows OrderPatchRequest to work without depending on webapp-specific implementations.
     */
    @FunctionalInterface
    public interface MultipartFileFactory {
        MultipartFile createMultipartFile(String name, String originalFilename, String contentType, byte[] content);
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Locale getLocale() {
        return locale;
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    public boolean hasStatusChange() {
        return status != null && !status.trim().isEmpty();
    }

    public boolean isUploadReceiptAction() {
        return "UPLOAD_RECEIPT".equalsIgnoreCase(paymentAction) || 
               (paymentAction == null && paymentReceiptImage != null);
    }

    public boolean isRejectPaymentAction() {
        return "REJECT_PAYMENT".equalsIgnoreCase(paymentAction);
    }

    public boolean hasRating() {
        return rating != null;
    }
}

