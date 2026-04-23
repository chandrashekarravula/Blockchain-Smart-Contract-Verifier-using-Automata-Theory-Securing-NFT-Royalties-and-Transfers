package com.verifier.parser;

public class Parser {
    private String contractCode;

    private boolean hasTransferLogic;
    private boolean hasRoyaltyImplementation;
    private boolean hasOwnershipValidation;
    private boolean hasExternalCallsWithoutGuards;

    public Parser(String contractCode) {
        this.contractCode = contractCode != null ? contractCode : "";
        parseCoreLogic();
    }

    private void parseCoreLogic() {
        // Detect Transfer logic
        this.hasTransferLogic = contractCode.contains("function transfer") || 
                                contractCode.contains("function safeTransfer") || 
                                contractCode.contains("_transfer(");

        // Detect Royalty Check
        // Matches standard EIP-2981 inputs or any custom royalty fee distribution
        this.hasRoyaltyImplementation = (contractCode.toLowerCase().contains("royalty") || contractCode.toLowerCase().contains("fee")) &&
                                        (contractCode.contains("require") || contractCode.contains("transfer(") || contractCode.contains("call{value:"));

        // Detect Ownership Validation (OnlyOwner or require checks)
        this.hasOwnershipValidation = contractCode.contains("onlyOwner") || 
                                      contractCode.contains("require(msg.sender == owner") || 
                                      contractCode.contains("require(_msgSender() == owner");

        // Detect Reentrancy / Unsafe external calls without nonReentrant wrapper or typical Checks-Effects-Interactions violation pattern
        boolean hasExternalCall = contractCode.contains(".call{value:") || contractCode.contains(".call.value(");
        boolean hasGuard = contractCode.contains("nonReentrant") || contractCode.contains("ReentrancyGuard");
        
        this.hasExternalCallsWithoutGuards = hasExternalCall && !hasGuard;
    }

    public String getContractCode() { return contractCode; }
    public boolean hasTransferLogic() { return hasTransferLogic; }
    public boolean hasRoyaltyImplementation() { return hasRoyaltyImplementation; }
    public boolean hasOwnershipValidation() { return hasOwnershipValidation; }
    public boolean hasExternalCallsWithoutGuards() { return hasExternalCallsWithoutGuards; }
}
