; ModuleID = 'output/llvm-benchmark/benchmark.ll'
source_filename = "output/llvm-benchmark/benchmark.ll"

@sink = global double 0.000000e+00

; Function Attrs: nofree norecurse nosync nounwind memory(readwrite, argmem: none, target_mem: none)
define noundef i32 @main() local_unnamed_addr #0 {
entry:
  br label %loop

loop:                                             ; preds = %loop, %entry
  %i.0 = phi i64 [ 0, %entry ], [ %next, %loop ]
  %x.0 = phi double [ 1.000000e+00, %entry ], [ %b, %loop ]
  %a = fadd double %x.0, f0x3EB0C6F7A0B5ED8D
  %b = fmul double %a, f0x3FF000001AD7F29B
  %next = add nuw nsw i64 %i.0, 1
  %done = icmp samesign ugt i64 %i.0, 999998
  br i1 %done, label %exit, label %loop

exit:                                             ; preds = %loop
  store volatile double %b, ptr @sink, align 8
  ret i32 0
}

attributes #0 = { nofree norecurse nosync nounwind memory(readwrite, argmem: none, target_mem: none) }
