; ModuleID = 'output/generated.ll'
source_filename = "output/generated.ll"

@.str = private unnamed_addr constant [26 x i8] c"MLTRACE prediction: %.2f\0A\00"

; Function Attrs: nofree nounwind
declare noundef i32 @printf(ptr noundef readonly captures(none), ...) local_unnamed_addr #0

; Function Attrs: nofree nounwind
define noundef i32 @main() local_unnamed_addr #0 {
entry:
  %printed = tail call i32 (ptr, ...) @printf(ptr nonnull dereferenceable(1) @.str, double 7.280000e+01)
  ret i32 0
}

attributes #0 = { nofree nounwind }
