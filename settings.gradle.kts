rootProject.name = "mizan"

include(":core:mizan-math-ir")
project(":core:mizan-math-ir").projectDir = file("core/mizan-math-ir")

include(":core:mizan-interpretation")
project(":core:mizan-interpretation").projectDir = file("core/mizan-interpretation")

include(":core:mizan-transformation")
project(":core:mizan-transformation").projectDir = file("core/mizan-transformation")

include(":core:mizan-transform-arithmetic")
project(":core:mizan-transform-arithmetic").projectDir = file("core/mizan-transform-arithmetic")

include(":core:mizan-verification")
project(":core:mizan-verification").projectDir = file("core/mizan-verification")

include(":integrations:mizan-lean")
project(":integrations:mizan-lean").projectDir = file("integrations/mizan-lean")
