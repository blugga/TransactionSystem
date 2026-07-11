// Skipping validation on class construction
data class Account(
    val id: String,
    val balance: Int
)

data class Transaction(
    val from: String,
    val to: String,
    val amount: Int
)
