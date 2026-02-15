package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.PaymentAction;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.InputStream;

public class OrderPatchFormData {
    
    @FormDataParam("status")
    @Pattern(regexp = OrderStatusConstants.VALIDATION_PATTERN, 
             message = "{validation.orderPatchFormData.status.pattern}")
    private String status;

    @FormDataParam("paymentAction")
    @Pattern(regexp = PaymentActionConstants.VALIDATION_PATTERN, 
             message = "{validation.orderPatchFormData.paymentAction.pattern}")
    private String paymentAction;

    @FormDataParam("image")
    private InputStream imageInputStream;

    @FormDataParam("rating")
    @Min(value = 1, message = "{validation.orderPatchFormData.rating.range}")
    @Max(value = 5, message = "{validation.orderPatchFormData.rating.range}")
    private Integer rating;

    @FormDataParam("comment")
    @Size(max = 500, message = "{validation.orderPatchFormData.comment.size}")
    private String comment;

    @AssertTrue(message = "{validation.orderPatchFormData.comment.required}")
    private boolean isCommentRequiredForDelivered() {
        if (status == null || !"DELIVERED".equals(status.trim())) {
            return true;
        }
        return comment != null && !comment.trim().isEmpty();
    }

    @AssertTrue(message = "{validation.orderPatchFormData.rating.required}")
    private boolean isRatingRequiredForDelivered() {
        if (status == null || !"DELIVERED".equals(status.trim())) {
            return true;
        }
        return rating != null && rating >= 1 && rating <= 5;
    }

    @AssertTrue(message = "{validation.orderPatchFormData.isImageRequiredForUploadReceipt}")
    private boolean isImageRequiredForUploadReceipt() {
        PaymentAction action = PaymentAction.fromString(paymentAction);
        if (action == null || action != PaymentAction.UPLOAD_RECEIPT) {
            return true; // Image not required if not uploading receipt
        }
        return imageInputStream != null;
    }

    @AssertTrue(message = "{validation.orderPatchFormData.isAtLeastOneOperationSpecified}")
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

