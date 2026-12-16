@sink = global double 0.0

define i32 @main() {
entry:
    %i = alloca i64
    %x = alloca double
    store i64 0, ptr %i
    store double 1.0, ptr %x
    br label %loop

loop:
    %count = load i64, ptr %i
    %value = load double, ptr %x
    %a = fadd double %value, 1.000000e-06
    %b = fmul double %a, 1.0000001
    store double %b, ptr %x
    %next = add i64 %count, 1
    store i64 %next, ptr %i
    %done = icmp sge i64 %next, 1000000
    br i1 %done, label %exit, label %loop

exit:
    %final = load double, ptr %x
    store volatile double %final, ptr @sink
    ret i32 0
}
