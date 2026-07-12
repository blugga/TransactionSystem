interface TransactionProcessor {
    /**
     *  Could consider moving to constructor/init block, would remove need for uninitialized case.
     *  Initialize account balances, clearing existing data if it exists
     *  Could consider allowing partial success, ie drop accounts with invalid balance or non 16 digit names
     */
    fun initBalances(accounts: List<Account>)

    /**
     * Return read only state of balances
     */
    fun getBalances(): Map<String, Account>

    /**
     * Could also allow partial success here, and return a list of failed transactions
     */
    fun process(transaction: Transaction)
}

class AccountsNotInitializedException : Exception()

sealed class InitializationException(message: String) : Exception(message) {
    data class DuplicateAccountId(val id: String) : InitializationException("Duplicate account id: $id")
    data class NegativeBalance(val id: String, val balance: Long) : InitializationException("Account $id balance of $balance cannot be negative")
}

sealed class TransactionException(message: String) : Exception(message) {
    data class InvalidAmount(val amount: Long) : TransactionException("Amount of $amount must be greater than zero")
    data class AccountNotFound(val id: String) : TransactionException("Account $id not found")
    data class SenderIsReceiver(val id: String): TransactionException("Account $id is both sender and receiver")
    data class InsufficientBalance(val id: String, val balance: Long, val amount: Long) : TransactionException("Account $id has balance $balance, insufficient for $amount transaction ")
}

class InMemoryTP : TransactionProcessor {
    val accounts: MutableMap<String, Account> = mutableMapOf()

    override fun initBalances(accounts: List<Account>) {
        this.accounts.clear()
        accounts.forEach { account ->
            if (this.accounts.contains(account.id)) throw InitializationException.DuplicateAccountId(account.id)
            if (account.balance < 0) throw InitializationException.NegativeBalance(account.id, account.balance)

            this.accounts[account.id] = account
        }
    }

    override fun getBalances(): Map<String, Account> {
        if (accounts.isEmpty()) throw AccountsNotInitializedException() // or could just return empty Map.
        return accounts
    }

    override fun process(transaction: Transaction) {
        if (accounts.isEmpty()) throw AccountsNotInitializedException()
        val fromAccount = accounts[transaction.from] ?: throw TransactionException.AccountNotFound(transaction.from)
        val toAccount = accounts[transaction.to] ?: throw TransactionException.AccountNotFound(transaction.to)
        if (fromAccount.id == toAccount.id) throw TransactionException.SenderIsReceiver(toAccount.id)

        if (transaction.amount <= 0) throw TransactionException.InvalidAmount(transaction.amount)

        if (fromAccount.balance < transaction.amount) throw TransactionException.InsufficientBalance(fromAccount.id, fromAccount.balance, transaction.amount)

        // Ideally transaction enforced atomically
        accounts[fromAccount.id] = fromAccount.copy(balance = fromAccount.balance - transaction.amount)
        accounts[toAccount.id] = toAccount.copy(balance = toAccount.balance + transaction.amount) // int overflow

    }
}

