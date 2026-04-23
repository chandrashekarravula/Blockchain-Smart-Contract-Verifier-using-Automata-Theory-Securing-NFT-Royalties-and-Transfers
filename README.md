# Blockchain Smart Contract Verifier using Automata Theory Securing NFT Royalties and Transfers

A semi-advanced system that accepts a Solidity smart contract and performs offline formal verification using Finite State Machine (FSM) modeling and Linear Temporal Logic (LTL)-based rule validation. 

The verification is purely offline; MetaMask is used strictly for authentication and no blockchain state or wallet address is passed to the backend for verification logic.

## Project Structure
- `/frontend` - React + Vite application
- `/backend` - Java Spring Boot application

## Features
- **MetaMask Authentication**: Connect wallet for simple login
- **Offline Parser**: Regex/AST-based smart contract structural parser
- **FSM Verification**: Models contract states (`Minted`, `Owned`, `Transferred`)
- **LTL Rule Validation**: Checks for Royalty Enforcement, Transfer Authorization, Reentrancy Safety
- **PDF Generation**: Downloadable verification report

## Prerequisites
- Node.js & npm (for frontend)
- JDK 17+ and Maven (for backend)
- MetaMask browser extension

## Setup instructions
*(To be completed after initial scaffolding)*
