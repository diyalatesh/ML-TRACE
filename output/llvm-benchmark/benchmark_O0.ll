; ModuleID = 'output/llvm-benchmark/benchmark.ll'
source_filename = "output/llvm-benchmark/benchmark.ll"

@sink = global double 0.000000e+00

define i32 @main() {
entry:
  %i = alloca i64, align 8
  %x = alloca double, align 8
  store i64 0, ptr %i, align 4
  store double 1.000000e+00, ptr %x, align 8
  br label %loop

loop:                                             ; preds = %loop, %entry
  %count = load i64, ptr %i, align 4
  %value = load double, ptr %x, align 8
  %a = fadd double %value, f0x3EB0C6F7A0B5ED8D
  %b = fmul double %a, f0x3FF000001AD7F29B
  store double %b, ptr %x, align 8
  %next = add i64 %count, 1
  store i64 %next, ptr %i, align 4
  %done = icmp sge i64 %next, 1000000
  br i1 %done, label %exit, label %loop

exit:                                             ; preds = %loop
  %final = load double, ptr %x, align 8
  store volatile double %final, ptr @sink, align 8
  ret i32 0
}
