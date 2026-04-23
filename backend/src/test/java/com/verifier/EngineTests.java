package com.verifier;

import com.verifier.engine.VerificationEngine;
import com.verifier.dto.VerifyResponse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EngineTests {

    @Test
    public void testValidContract() {
        String code = "contract NFT { \n" +
                      "  address owner; \n" +
                      "  function transfer() public { require(msg.sender == owner); } \n" +
                      "  function checkFee() public { require(fee > 0); } \n" + // matches 'fee' + 'require' -> royalty
                      "  function mint() public {} \n" +
                      "}";
        VerificationEngine engine = new VerificationEngine();
        VerifyResponse res = engine.verify(code);
        assertTrue(res.isRoyaltyValid(), "Royalty should be valid");
        assertTrue(res.isTransferValid(), "Transfer should be valid");
        assertTrue(res.isReentrancySafe(), "Reentrancy should be safe");
        assertEquals("SECURE", res.getOverallStatus(), "Overall should be SECURE");
    }

    @Test
    public void testInvalidContractMissingRoyalty() {
        String code = "contract NFT { \n" +
                      "  address owner; \n" +
                      "  function transfer() public { require(msg.sender == owner); } \n" +
                      "  // No additional requirement check \n" +
                      "}";
        VerificationEngine engine = new VerificationEngine();
        VerifyResponse res = engine.verify(code);
        assertFalse(res.isRoyaltyValid(), "Royalty should be invalid");
        assertTrue(res.isTransferValid(), "Transfer should be valid");
        assertTrue(res.isReentrancySafe(), "Reentrancy should be safe");
        assertEquals("VULNERABLE", res.getOverallStatus(), "Overall should be VULNERABLE");
    }

    @Test
    public void testVulnerableContractNoOwnership() {
        String code = "contract NFT { \n" +
                      "  function transfer() public { /* missing owner check */ } \n" +
                      "  function checkFee() public { require(fee); } \n" +
                      "}";
        VerificationEngine engine = new VerificationEngine();
        VerifyResponse res = engine.verify(code);
        assertTrue(res.isRoyaltyValid(), "Royalty should be valid");
        assertFalse(res.isTransferValid(), "Transfer should be invalid due to missing owner check");
        assertEquals("VULNERABLE", res.getOverallStatus(), "Overall should be VULNERABLE");
    }

    @Test
    public void testVulnerableContractReentrancy() {
         String code = "contract NFT { \n" +
                      "  function transfer() public { require(msg.sender == owner); } \n" +
                      "  function checkFee() public { require(fee); } \n" +
                      "  function withdraw() public { (bool s, ) = msg.sender.call{value: 1}(); } \n" + // unsafe call
                      "}";
        VerificationEngine engine = new VerificationEngine();
        VerifyResponse res = engine.verify(code);
        assertFalse(res.isReentrancySafe(), "Reentrancy should be vulnerable");
        assertEquals("VULNERABLE", res.getOverallStatus(), "Overall should be VULNERABLE");
    }
}
