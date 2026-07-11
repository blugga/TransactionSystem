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
    class DuplicateAccountId(id: String) : InitializationException("Duplicate account id: $id")
    class NegativeBalance(id: String) : InitializationException("Account $id balance cannot be negative")
}

sealed class TransactionException(message: String) : Exception(message) {
    class InvalidAmount(message: String) : TransactionException(message)
    class AccountNotFound(message: String) : TransactionException(message)
}

class InMemoryTP : TransactionProcessor {
    val accounts: MutableMap<String, Account> = mutableMapOf()

    override fun initBalances(accounts: List<Account>) {
        this.accounts.clear()
        accounts.forEach { account ->
            if (this.accounts.contains(account.id)) throw InitializationException.DuplicateAccountId(account.id)
            if (account.balance < 0) throw InitializationException.NegativeBalance(account.id)

            this.accounts[account.id] = account
        }
    }

    override fun getBalances(): Map<String, Account> {
        if (accounts.isEmpty()) throw AccountsNotInitializedException()
        return accounts
    }

    override fun process(transaction: Transaction) {
        if (accounts.isEmpty()) throw AccountsNotInitializedException()
        TODO("Not yet implemented")
    }
}

