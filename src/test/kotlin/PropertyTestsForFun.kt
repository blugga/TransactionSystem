import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.set
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.kotest.property.forAll

class PropertyTestsForFun : DescribeSpec({
    // Generates a list of distinct by id valid accounts
    val distinctAccounts: Arb<List<Account>> = Arb.bind(
        Arb.set(Arb.string(16..16, "0123456789"), 2..10),
        Arb.list(Arb.long(1L..10000000L), 10..10)
    ) { ids, balances ->
        ids.zip(balances) { id, balance -> Account(id, balance) }
    }
    // Generates a random list of accounts, and a valid transaction
    val arbAccountsWithTransaction: Arb<Pair<List<Account>, Transaction>> =
        distinctAccounts.flatMap { accounts ->
            Arb.of(accounts).flatMap { fromAccount ->
                val toCandidates = accounts.filter { it.id != fromAccount.id }
                Arb.of(toCandidates).flatMap { toAccount ->
                    Arb.long(1..fromAccount.balance).map { amount ->
                        Transaction(fromAccount.id, toAccount.id, amount)
                    }
                }
            }.map { transaction -> accounts to transaction }
        }

    it("Without processing transactions, balances are unchanged") {
        checkAll(distinctAccounts) { accounts ->
            val tp = InMemoryTP()
            tp.initBalances(accounts)
            val retrievedAccounts = tp.getBalances().values

            retrievedAccounts shouldContainExactlyInAnyOrder accounts
        }
    }

    it("After a transaction, total money is the same") {
        forAll(arbAccountsWithTransaction) { (accounts, transaction) ->
            val totalBefore = accounts.sumOf { it.balance }
            val tp = InMemoryTP()
            tp.initBalances(accounts)
            tp.process(transaction)
            val totalAfter = tp.getBalances().values.sumOf { it.balance }

            totalBefore == totalAfter
        }
    }
})
