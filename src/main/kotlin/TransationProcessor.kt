interface TransactionProcessor {
    // Consider moving to constructor/init block
    fun initBalances(accounts: List<Account>)

    fun getBalances(): List<Account>

    fun process(transaction: Transaction)
}

class AccountsNotInitializedException : Exception()

sealed class TransactionException(message: String) : Exception(message) {
    class InvalidAmount(message: String) : TransactionException(message)
    class AccountNotFound(message: String) : TransactionException(message)
}

sealed class InitializationException(message: String) : Exception(message) {
    class DuplicateAccountId(message: String) : InitializationException(message)
    class NegativeBalance(message: String) : InitializationException(message)
}

class InMemoryTP : TransactionProcessor {
    override fun initBalances(accounts: List<Account>) {
        TODO("Not yet implemented")
    }

    override fun getBalances(): List<Account> {
        TODO("Not yet implemented")
    }

    override fun process(transaction: Transaction) {

    }
}

