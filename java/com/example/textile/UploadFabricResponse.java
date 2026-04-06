package com.example.textile;

public class UploadFabricResponse {
    private String status;
    private String message;
    private String result;
    private String defect_type;
    private String similar_image;

    public UploadFabricResponse(String status, String message, String result, String defect_type, String similar_image) {
        this.status = status;
        this.message = message;
        this.result = result;
        this.defect_type = defect_type;
        this.similar_image = similar_image;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getDefect_type() {
        return defect_type;
    }

    public void setDefect_type(String defect_type) {
        this.defect_type = defect_type;
    }

    public String getSimilar_image() {
        return similar_image;
    }

    public void setSimilar_image(String similar_image) {
        this.similar_image = similar_image;
    }
}