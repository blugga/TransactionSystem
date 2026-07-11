import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.spec.style.describeSpec

class TransactionProcessorSuite: DescribeSpec({
    include(transactionProcessorTests("inMemory") { InMemoryTP() })
})

fun transactionProcessorTests(name: String, tpFac: () -> TransactionProcessor) = describeSpec{
    describe("InMemoryTP") {
        context("when no accounts are initialized") {
            val uninitializedTP = tpFac()
            it("throws exception when retrieving balance") {
                shouldThrow<AccountsNotInitializedException> {
                    uninitializedTP.getBalances()
                }
            }
            it("throws exception processing transaction") {
                shouldThrow<AccountsNotInitializedException> {
                    uninitializedTP.process(Transaction("from", "to", 10))
                }
            }
        }
    }
}
