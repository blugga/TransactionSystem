interface TransactionProcessor {
    // Consider moving to constructor/init block
    // Initialize account balances, clearing existing data if it exists
    fun initBalances(accounts: List<Account>)

    // Return read only state of balances
    fun getBalances(): Map<String, Account>

    fun process(transaction: Transaction)
}

class AccountsNotInitializedException : Exception()

sealed class InitializationException(message: String) : Exception(message) {
    data class DuplicateAccountId(val id: String) : InitializationException("Duplicate account id: $id")
    data class NegativeBalance(val id: String, val balance: Int) : InitializationException("Account $id balance of $balance cannot be negative")
}

sealed class TransactionException(message: String) : Exception(message) {
    data class InvalidAmount(val amount: Int) : TransactionException("Amount of $amount must be greater than zero")
    data class AccountNotFound(val id: String) : TransactionException("Account $id not found")
    data class SenderIsReceiver(val id: String): TransactionException("Account $id is both sender and receiver")
    data class InsufficientBalance(val id: String, val balance: Int, val amount: Int) : TransactionException("Account $id had balance $balance, insufficient for $amount transaction ")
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
        if (accounts.isEmpty()) throw AccountsNotInitializedException()
        return accounts
    }

    override fun process(transaction: Transaction) {
        if (accounts.isEmpty()) throw AccountsNotInitializedException()
        val fromAccount = accounts[transaction.from] ?: throw TransactionException.AccountNotFound(transaction.from)
        val toAccount = accounts[transaction.to] ?: throw TransactionException.AccountNotFound(transaction.to)
        if (fromAccount.id == toAccount.id) throw TransactionException.SenderIsReceiver(toAccount.id)

        if (transaction.amount <= 0) throw TransactionException.InvalidAmount(transaction.amount)

        if (fromAccount.balance < transaction.amount) throw TransactionException.InsufficientBalance(fromAccount.id, fromAccount.balance, transaction.amount)

        accounts[fromAccount.id] = fromAccount.copy(balance = fromAccount.balance - transaction.amount)
        accounts[toAccount.id] = toAccount.copy(balance = toAccount.balance + transaction.amount) // overflow

    }
}

