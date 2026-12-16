@.str = private unnamed_addr constant [26 x i8] c"MLTRACE prediction: %.2f\0A\00"

declare i32 @printf(ptr, ...)

define i32 @main() {
entry:
  %format = getelementptr inbounds [26 x i8], ptr @.str, i64 0, i64 0
  %printed = call i32 (ptr, ...) @printf(ptr %format, double 7.28000000000000000e+01)
  ret i32 0
}
