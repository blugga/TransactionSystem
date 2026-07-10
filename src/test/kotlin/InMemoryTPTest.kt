import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec

class InMemoryTPTest : DescribeSpec({
    describe("InMemoryTP") {
        context("when no accounts are initialized") {
            it("throws exception when retrieving balance") {
                val tp = InMemoryTP()
                shouldThrow<AccountsNotInitializedException> {
                    tp.getBalances()
                }
            }
            it("throws exception processing transaction") {
                val tp = InMemoryTP()
                shouldThrow<AccountsNotInitializedException> {
                    tp.process(Transaction("from", "to", 10))
                }
            }
        }
    }
})
