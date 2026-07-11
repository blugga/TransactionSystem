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
                shouldThrow<InitializationException.DuplicateAccountId> {
                    tp.initBalances(listOf(
                        Account("1234567890123456", 0),
                        Account("1234567890123456", 0)
                    ))
                }
            }
            it("throws NegativeBalance exception when an Account has negative balance") {
                shouldThrow<InitializationException.NegativeBalance> {
                    tp.initBalances(listOf(
                        Account("1234567890123456", -10),
                    ))
                }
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
    }
}

val validAccounts = listOf(
    Account("1111234522226789", 500000),
    Account("1111234522221234",1000000),
    Account("2222123433331212",55000),
    Account("1212343433335665",120000),
    Account("3212343433335755",120000)
)
