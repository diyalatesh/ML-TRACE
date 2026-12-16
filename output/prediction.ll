
@.str = private unnamed_addr constant [26 x i8] c"MLTRACE prediction: %.2f\0A\00", align 1

declare i32 @printf(ptr, ...)

define i32 @main() {
entry:
    %result = fadd double 0x4052333333333333, 0.000000e+00
    %format = getelementptr inbounds [26 x i8], ptr @.str, i64 0, i64 0
    %printed = call i32 (ptr, ...) @printf(ptr %format, double %result)
    ret i32 0
}
