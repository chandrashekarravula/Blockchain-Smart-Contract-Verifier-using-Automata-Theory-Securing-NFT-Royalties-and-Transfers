package com.verifier.engine;

import com.verifier.parser.Parser;
import com.verifier.fsm.FsmModule;
import com.verifier.ltl.LtlVerifier;
import com.verifier.dto.VerifyResponse;

public class VerificationEngine {

    public VerifyResponse verify(String contractCode) {
        if (contractCode == null || contractCode.trim().isEmpty()) {
            return new VerifyResponse(false, false, false, "VULNERABLE", "Input contract code is empty.");
        }

        Parser parser = new Parser(contractCode);
        FsmModule fsm = new FsmModule(parser);
        LtlVerifier ltl = new LtlVerifier(parser);

        boolean royaltyValid = ltl.verifyRoyaltyRule();
        boolean transferValid = ltl.verifyAuthorizationRule();
        boolean reentrancySafe = ltl.verifyReentrancyRule();
        boolean fsmValid = fsm.isTransitionsValid();

        boolean overallSecure = royaltyValid && transferValid && reentrancySafe && fsmValid;
        String overallStatus = overallSecure ? "SECURE" : "VULNERABLE";

        StringBuilder msg = new StringBuilder();
        msg.append("=== Verification Report ===\n\n");
        msg.append("FSM State Trace:\n").append(fsm.getTraceLog()).append("\n");
        msg.append("LTL Properties:\n");
        msg.append(royaltyValid ? "✓ G(transfer -> F(royaltyPaid)) HOLD\n" : "✗ G(transfer -> F(royaltyPaid)) VIOLATED: Missing royalty check on transfer.\n");
        msg.append(transferValid ? "✓ G(transfer -> onlyOwner) HOLD\n" : "✗ G(transfer -> onlyOwner) VIOLATED: Missing ownership requirement.\n");
        msg.append(reentrancySafe ? "✓ Reentrancy Safety HOLD\n" : "✗ Reentrancy Safety VIOLATED: Unsafe external call detected without guard.\n");

        if (!overallSecure) {
            msg.append("\nCounterexample generated:\n");
            if (!royaltyValid) msg.append("- State transitioned to TRANSFERRED without ROYALTY logic executed.\n");
            if (!transferValid) msg.append("- State transitioned to TRANSFERRED by UNAUTHORIZED actor.\n");
            if (!reentrancySafe) msg.append("- Malicious reentrancy attack can loop execution before state updates.\n");
            if (!fsmValid) msg.append("- Valid states unreachable due to lack of transfer logic.\n");
        }

        return new VerifyResponse(
            royaltyValid,
            transferValid,
            reentrancySafe,
            overallStatus,
            msg.toString()
        );
    }
}
