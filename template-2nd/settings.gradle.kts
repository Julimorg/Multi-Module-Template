rootProject.name = "ecommerce-parent"

// ─── Common ───────────────────────────────────────────
include(":common:common-dto")
include(":common:common-exception")
include(":common:common-utils")

// ─── Infrastructure ───────────────────────────────────
include(":infrastructure:infra-database")
include(":infrastructure:infra-redis")
include(":infrastructure:infra-kafka")
include(":infrastructure:infra-elasticsearch")
include(":infrastructure:infra-email")
include(":infrastructure:infra-storage")

// ─── Business Modules ─────────────────────────────────
include(":modules:module-auth")
include(":modules:module-user")
include(":modules:module-product")
include(":modules:module-order")
include(":modules:module-notification")
include(":modules:module-invoice")

// ─── Bootstrap ────────────────────────────────────────
include(":app-bootstrap")
