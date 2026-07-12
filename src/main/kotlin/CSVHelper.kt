import java.io.File
import kotlin.math.abs

/**
 * Assuming valid input, ignoring cases like escaped commas etc, not huge files requiring buffered reading
 */
fun parseBalances(path: String): List<Account> {
    return File(path).readLines().map { line ->
        val tokens = line.split(",")
        val accountId = tokens[0]
        val balanceDouble = tokens[1].toDouble()
        val balanceLong = (balanceDouble * 100).toLong()
        Account(accountId, balanceLong)
    }
}

fun parseTransactions(path: String): List<Transaction> {
    return File(path).readLines().map { line ->
        val tokens = line.split(",")
        val fromId = tokens[0]
        val toId = tokens[1]
        val amountDouble = tokens[2].toDouble()
        val amountLong = (amountDouble * 100).toLong()
        Transaction(fromId, toId, amountLong)
    }
}

fun writeBalances(path: String, accounts: List<Account>) {
    val output = File(path)

    output.bufferedWriter().use { writer ->
        accounts.forEach { account ->
            writer.write("${account.id},${printMoney(account.balance)}\n")
        }
    }
}

fun printMoney(balance: Long): String {
    val balanceDollars = balance / 100
    val balanceCents = abs(balance) % 100
    return "${balanceDollars}.${balanceCents.toString().padStart(2, '0')}"
}
