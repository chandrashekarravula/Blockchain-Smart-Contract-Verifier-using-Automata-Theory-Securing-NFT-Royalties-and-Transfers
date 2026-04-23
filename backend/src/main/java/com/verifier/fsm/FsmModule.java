package com.verifier.fsm;

import com.verifier.parser.Parser;

public class FsmModule {
    private Parser parser;
    private boolean validTransitions;
    private String traceLog;

    public FsmModule(Parser parser) {
        this.parser = parser;
        buildAndVerifyFsm();
    }

    private void buildAndVerifyFsm() {
        // States: MINTED, OWNED, TRANSFERRED
        boolean canMint = parser.getContractCode().contains("mint") || parser.getContractCode().contains("_mint(");
        boolean canTransfer = parser.hasTransferLogic();
        
        StringBuilder trace = new StringBuilder();
        trace.append("Initial State: [UNINITIALIZED]\n");
        
        if (canMint) {
            trace.append("Transition: mint() -> State: [MINTED]\n");
            trace.append("Automatic State Transition: [MINTED] -> [OWNED]\n");
            if (canTransfer) {
                trace.append("Transition: transfer() -> State: [TRANSFERRED]\n");
                this.validTransitions = true;
            } else {
                trace.append("ERROR: Cannot transition to [TRANSFERRED]. Transfer logic missing.\n");
                this.validTransitions = false;
            }
        } else {
            trace.append("ERROR: Cannot reach [MINTED] state. Mint logic missing.\n");
            // Still check if transfer is possible to determine transition validity from OWNED to TRANSFERRED
            if (canTransfer) {
                trace.append("Warning: Contract assumed to be externally minted. Transition: transfer() -> State: [TRANSFERRED]\n");
                this.validTransitions = true;
            } else {
                this.validTransitions = false;
            }
        }
        
        this.traceLog = trace.toString();
    }

    public boolean isTransitionsValid() {
        return validTransitions;
    }

    public String getTraceLog() {
        return traceLog;
    }
}
