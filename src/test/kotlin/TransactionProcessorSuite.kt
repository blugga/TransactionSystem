import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.spec.style.describeSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class TransactionProcessorSuite: DescribeSpec({
    include(transactionProcessorTests("inMemory") { InMemoryTP() })
})

fun transactionProcessorTests(name: String, tpFac: () -> TransactionProcessor) = describeSpec{
    describe("InMemoryTP") {
        context("when no accounts are initialized") {
            val uninitializedTP = tpFac()
            it("throws AccountsNotInitializedException when retrieving balance") {
                shouldThrow<AccountsNotInitializedException> {
                    uninitializedTP.getBalances()
                }
            }
            it("throws AccountsNotInitializedException processing transaction") {
                shouldThrow<AccountsNotInitializedException> {
                    uninitializedTP.process(Transaction("from", "to", 10))
                }
            }
        }

        context("when initializing accounts") {
            val tp = tpFac()
            it("throws DuplicateAccountException when duplicate accounts present") {
                val exception = shouldThrow<InitializationException.DuplicateAccountId> {
                    tp.initBalances(listOf(
                        Account("1234567890123456", 0),
                        Account("1234567890123456", 0)
                    ))
                }
                exception.id shouldBe "1234567890123456"
            }
            it("throws NegativeBalance exception when an Account has negative balance") {
                val exception = shouldThrow<InitializationException.NegativeBalance> {
                    tp.initBalances(listOf(
                        Account("1234567890123456", -10),
                    ))
                }
                exception.id shouldBe "1234567890123456"
                exception.balance shouldBe -10
            }
            it("succeeds with valid account list") {
                shouldNotThrowAny {
                    tp.initBalances(validAccounts)
                }
            }
        }

        context("when retrieving balances") {
            it("returns identical results to initialization") {
                val tp = tpFac()
                tp.initBalances(validAccounts)
                val balances = tp.getBalances()

                balances.size shouldBe validAccounts.size

                validAccounts.forEach { account ->
                    balances.values shouldContain (account)
                }
            }
        }

        context("when processing transaction balances") {
            val tp = tpFac()
            tp.initBalances(validAccounts)
            it("throws AccountNotFound exception when source account does not exist") {
                val exception = shouldThrow<TransactionException.AccountNotFound> {
                    tp.process(Transaction("0000000000000000", "1111234522226789", 10))
                }
                exception.id shouldBe "0000000000000000"
            }
            it("throws AccountNotFound exception when destination account does not exist"){
                val exception = shouldThrow<TransactionException.AccountNotFound> {
                    tp.process(Transaction("1111234522226789", "0000000000000000", 10))
                }
                exception.id shouldBe "0000000000000000"
            }
            it("throws SenderIsReceiver exception when source and destination account are the same"){
                val exception = shouldThrow<TransactionException.SenderIsReceiver> {
                    tp.process(Transaction("1111234522226789", "1111234522226789", 10))
                }
                exception.id shouldBe "1111234522226789"
            }
            it("throws InvalidAmount exception when amount is less than or equal to zero") {
                val exception = shouldThrow<TransactionException.InvalidAmount> {
                    tp.process(Transaction("1212343433335665", "1111234522226789", -10))
                }
                exception.amount shouldBe -10
                val exception2 = shouldThrow<TransactionException.InvalidAmount> {
                    tp.process(Transaction("1212343433335665", "1111234522226789", 0))
                }
                exception2.amount shouldBe 0
            }
            it("throws InsufficientBalance exception when from account balance is less than amount") {
                val exception = shouldThrow<TransactionException.InsufficientBalance> {
                    tp.process(Transaction("1111234522226789", "1111234522221234", 500001))
                }
                exception.id shouldBe "1111234522226789"
                exception.balance shouldBe 500000
                exception.amount shouldBe 500001
            }
            it("successfully processes transactions for valid transactions") {
                validTransactions.forEach { transaction -> tp.process(transaction) }
                val balances = tp.getBalances()

                balances.size shouldBe validAccounts.size
                balances["1111234522226789"]!!.balance shouldBe 482050
                balances["1111234522221234"]!!.balance shouldBe 997440
                balances["2222123433331212"]!!.balance shouldBe 155000
                balances["1212343433335665"]!!.balance shouldBe 172560
                balances["3212343433335755"]!!.balance shouldBe 4867950
            }

        }
    }
}

val validAccounts = listOf(
    Account("1111234522226789", 500000),
    Account("1111234522221234",1000000),
    Account("2222123433331212",55000),
    Account("1212343433335665",120000),
    Account("3212343433335755",5000000)
)

val validTransactions = listOf(
    Transaction("1111234522226789", "1212343433335665", 50000),
    Transaction("3212343433335755", "2222123433331212", 100000),
    Transaction("3212343433335755", "1111234522226789", 32050),
    Transaction("1111234522221234", "1212343433335665", 2560)
)
