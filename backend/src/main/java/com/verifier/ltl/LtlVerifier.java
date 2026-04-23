package com.verifier.ltl;

import com.verifier.parser.Parser;

public class LtlVerifier {
    private Parser parser;

    public LtlVerifier(Parser parser) {
        this.parser = parser;
    }

    // LTL property 1: G(transfer -> F(royaltyPaid))
    public boolean verifyRoyaltyRule() {
        // If contract cannot transfer, rule is trivially satisfied or N/A
        if (!parser.hasTransferLogic()) return false; 
        
        return parser.hasRoyaltyImplementation();
    }

    // LTL property 2: G(transfer -> onlyOwner)
    public boolean verifyAuthorizationRule() {
        if (!parser.hasTransferLogic()) return false;
        
        return parser.hasOwnershipValidation();
    }

    // LTL property 3: G(externalCall -> previouslyUpdatedState)
    public boolean verifyReentrancyRule() {
        // Safe if there are no unsafe calls
        return !parser.hasExternalCallsWithoutGuards();
    }
}
