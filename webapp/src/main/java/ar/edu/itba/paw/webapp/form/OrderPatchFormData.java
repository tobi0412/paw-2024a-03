package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.InputStream;

public class OrderPatchFormData {
    
    @FormDataParam("status")
    @Pattern(regexp = "PENDING_CONFIRMATION|REJECTED|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|DELIVERED", 
             message = "Status must be one of: PENDING_CONFIRMATION, REJECTED, PENDING_PAYMENT, PAYMENT_MADE, READY_FOR_PICKUP, DELIVERED")
    private String status;

    @FormDataParam("paymentAction")
    @Pattern(regexp = "UPLOAD_RECEIPT|REJECT_PAYMENT", 
             message = "Payment action must be UPLOAD_RECEIPT or REJECT_PAYMENT")
    private String paymentAction;

    @FormDataParam("image")
    private InputStream imageInputStream;

    @FormDataParam("rating")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    @FormDataParam("comment")
    @NotBlank(message = "Comment is required")
    @Size(max = 500, message = "Comment must not exceed 500 characters")
    private String comment;

    @AssertTrue(message = "Image is required when paymentAction is UPLOAD_RECEIPT")
    private boolean isImageRequiredForUploadReceipt() {
        if (paymentAction == null || !"UPLOAD_RECEIPT".equalsIgnoreCase(paymentAction)) {
            return true; // Image not required if not uploading receipt
        }
        return imageInputStream != null;
    }

    @AssertTrue(message = "At least one operation (status, paymentAction, or rating) must be specified")
    private boolean isAtLeastOneOperationSpecified() {
        boolean hasStatus = status != null && !status.trim().isEmpty();
        boolean hasPaymentAction = paymentAction != null && !paymentAction.trim().isEmpty();
        boolean hasRating = rating != null;
        return hasStatus || hasPaymentAction || hasRating;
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

    public InputStream getImageInputStream() {
        return imageInputStream;
    }

    public void setImageInputStream(InputStream imageInputStream) {
        this.imageInputStream = imageInputStream;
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
}

