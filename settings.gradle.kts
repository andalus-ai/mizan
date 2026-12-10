rootProject.name = "mizan"

include(":core:mizan-math-ir")
project(":core:mizan-math-ir").projectDir = file("core/mizan-math-ir")

include(":core:mizan-interpretation")
project(":core:mizan-interpretation").projectDir = file("core/mizan-interpretation")
