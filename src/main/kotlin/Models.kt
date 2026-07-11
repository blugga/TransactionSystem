// Skipping validation on class construction
data class Account(
    val id: String,
    val balance: Long
)

data class Transaction(
    val from: String,
    val to: String,
    val amount: Long
)
