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
```

Run:
```bash
java -cp output Dashboard
```


## Application Screenshots

### 1. Main Dashboard
![MLTRACE Dashboard](screenshots/dashboard.png)

### 2. Prediction Result
![Prediction Result](screenshots/prediction.png)

### 3. LLVM Benchmark
![LLVM Benchmark](screenshots/benchmark.png)

### 4. Prediction History
![Prediction History](screenshots/prediction-history.png)

### 5. Dataset Viewer
![Dataset Viewer](screenshots/dataset-viewer.png)

### 6. Residual Analysis
![Residual Analysis](screenshots/residual-analysis.png)
