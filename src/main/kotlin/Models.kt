/**
 * Skipping validation on class construction, although negative amount for transaction and identical to and from
 * account ids is probably a good candidate.
 */
data class Account(
    val id: String,
    val balance: Long
)

data class Transaction(
    val from: String,
    val to: String,
    val amount: Long
) {
    override fun toString(): String {
        return "Transaction(from=$from, to=$to, amount=${printMoney(amount)}"
    }
}
