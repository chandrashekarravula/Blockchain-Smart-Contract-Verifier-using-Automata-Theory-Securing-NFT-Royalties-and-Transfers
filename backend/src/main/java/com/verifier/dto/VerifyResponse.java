package com.verifier.dto;

public class VerifyResponse {
    private boolean royaltyValid;
    private boolean transferValid;
    private boolean reentrancySafe;
    private String overallStatus;
    private String message;
    private String pdfBase64;

    public VerifyResponse() {}

    public VerifyResponse(boolean royaltyValid, boolean transferValid, boolean reentrancySafe, String overallStatus, String message) {
        this.royaltyValid = royaltyValid;
        this.transferValid = transferValid;
        this.reentrancySafe = reentrancySafe;
        this.overallStatus = overallStatus;
        this.message = message;
    }

    public boolean isRoyaltyValid() { return royaltyValid; }
    public void setRoyaltyValid(boolean royaltyValid) { this.royaltyValid = royaltyValid; }

    public boolean isTransferValid() { return transferValid; }
    public void setTransferValid(boolean transferValid) { this.transferValid = transferValid; }

    public boolean isReentrancySafe() { return reentrancySafe; }
    public void setReentrancySafe(boolean reentrancySafe) { this.reentrancySafe = reentrancySafe; }

    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPdfBase64() { return pdfBase64; }
    public void setPdfBase64(String pdfBase64) { this.pdfBase64 = pdfBase64; }
}
