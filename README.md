# MLTRACE
### Machine Learning Execution & Compiler Optimization Platform

MLTRACE is a Java-based machine learning analytics platform
integrated with LLVM compiler optimization.

## Features
- Linear Regression prediction
- CSV dataset upload
- MAE, RMSE and R² evaluation
- Actual vs Predicted visualization
- Residual analysis
- LLVM IR generation
- O0, O2 and O3 optimization
- Java and LLVM performance benchmarking

## Technologies
- Java 17
- Java Swing
- LLVM 23.1.7
- C
- Linear Regression
- Git and GitHub

## Project Structure
- src/ - Java source code
- src/ml/ - Machine learning module
- src/llvm/ - LLVM programs and IR files

## How to Run

Compile:
```bash
javac -d output $(find src -name "*.java")
