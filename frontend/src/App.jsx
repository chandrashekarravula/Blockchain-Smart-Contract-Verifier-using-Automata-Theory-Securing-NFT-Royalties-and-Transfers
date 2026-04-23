import { useState } from 'react'
import { ethers } from 'ethers'
import './index.css'

function App() {
  const [account, setAccount] = useState('')
  const [code, setCode] = useState('')
  const [isVerifying, setIsVerifying] = useState(false)
  const [results, setResults] = useState(null)

  const connectWallet = async () => {
    if (window.ethereum) {
      try {
        const provider = new ethers.BrowserProvider(window.ethereum)
        const accounts = await provider.send("eth_requestAccounts", [])
        if (accounts.length > 0) {
          setAccount(accounts[0])
        }
      } catch (err) {
        console.error("Failed to connect wallet", err)
        alert("Failed to connect to MetaMask")
      }
    } else {
      alert("MetaMask is not installed. Please install it to use this app.")
    }
  }

  const handleVerify = async () => {
    if (!account) {
      alert("Please connect your wallet first.")
      return
    }
    if (!code.trim()) {
      alert("Please input smart contract code.")
      return
    }

    setIsVerifying(true)
    try {
      const response = await fetch('http://localhost:8081/api/verify', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ contractCode: code })
      })
      
      if (!response.ok) {
        throw new Error("HTTP error " + response.status)
      }
      
      const data = await response.json()
      setResults(data)
    } catch (err) {
      console.error(err)
      alert("Verification failed.")
    } finally {
      setIsVerifying(false)
    }
  }

  const handleDownloadPdf = () => {
    if (results && results.pdfBase64) {
      const linkSource = `data:application/pdf;base64,${results.pdfBase64}`;
      const downloadLink = document.createElement("a");
      const fileName = "SmartContract_Verification_Report.pdf";
      downloadLink.href = linkSource;
      downloadLink.download = fileName;
      downloadLink.click();
    } else {
      alert("PDF report is not available.");
    }
  }

  return (
    <div className="container">
      <header>
        <div>
          <h1>Smart Contract Verifier</h1>
          <div className="subtitle">Automata Theory & LTL-based verification for NFTs</div>
        </div>
        <div>
          {account ? (
            <div className="wallet-status">
              <span className="dot">●</span> Connected: {account.slice(0,6)}...{account.slice(-4)}
            </div>
          ) : (
            <button className="btn" onClick={connectWallet}>Connect MetaMask</button>
          )}
        </div>
      </header>

      <main>
        <div className="editor-group">
          <label>Solidity Source Code</label>
          <textarea 
            placeholder="// Paste your ERC721 smart contract here..."
            value={code}
            onChange={(e) => setCode(e.target.value)}
          ></textarea>
        </div>
        
        <div className="actions">
          <button 
            className="btn" 
            onClick={handleVerify} 
            disabled={!account || isVerifying || !code.trim()}
          >
            {isVerifying ? 'Verifying...' : 'Verify Contract'}
          </button>
        </div>

        {results && (
          <div className="results">
            <h2>Verification Report</h2>
            
            <div className="results-grid">
              <div className={`result-card ${results.royaltyValid ? 'valid' : 'invalid'}`}>
                <span className="card-title">Royalty Enforcement</span>
                <span className={`card-value ${results.royaltyValid}`}>
                  {results.royaltyValid ? 'VALID' : 'INVALID'}
                </span>
              </div>
              
              <div className={`result-card ${results.transferValid ? 'valid' : 'invalid'}`}>
                <span className="card-title">Transfer Authorization</span>
                <span className={`card-value ${results.transferValid}`}>
                  {results.transferValid ? 'VALID' : 'INVALID'}
                </span>
              </div>
              
              <div className={`result-card ${results.reentrancySafe ? 'valid' : 'invalid'}`}>
                <span className="card-title">Reentrancy Safety</span>
                <span className={`card-value ${results.reentrancySafe}`}>
                  {results.reentrancySafe ? 'SAFE' : 'VULNERABLE'}
                </span>
              </div>
            </div>

            <div className={`overall-status ${results.overallStatus.toLowerCase()}`}>
              System Status: {results.overallStatus}
            </div>

            <div className="message-box">
              {results.message}
            </div>

            <button className="btn download-btn" onClick={handleDownloadPdf}>
              Download PDF Report
            </button>
          </div>
        )}
      </main>
    </div>
  )
}

export default App
