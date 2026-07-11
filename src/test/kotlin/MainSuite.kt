import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContain
import java.nio.file.Files

class MainSuite: DescribeSpec ({
    context("Application") {
        it("should parse balances, process transactions, and output correct result") {
            val balances = Files.createTempFile("tp_balances", ".csv").toFile()
            val transactions = Files.createTempFile("tp_transactions", ".csv").toFile()
            val output = Files.createTempFile("tp_output", ".csv").toFile()
            try {
                val balanceContent = """
                    1111234522226789,5000.00
                    1111234522221234,10000.00
                    2222123433331212,550.00
                    1212343433335665,1200.00
                    3212343433335755,50000.00
                """.trimIndent()
                balances.writeText(balanceContent)

                val transactionContent = """
                    1111234522226789,1212343433335665,500.00
                    3212343433335755,2222123433331212,1000.00
                    3212343433335755,1111234522226789,320.50
                    1111234522221234,1212343433335665,25.60
                """.trimIndent()
                transactions.writeText(transactionContent)

                main(arrayOf(balances.path, transactions.path, output.path))

                // Order of accounts in output does not matter
                val outputLines = output.readLines()
                outputLines.shouldContain("1111234522226789,4820.50")
                outputLines.shouldContain("1111234522221234,9974.40")
                outputLines.shouldContain("2222123433331212,1550.00")
                outputLines.shouldContain("1212343433335665,1725.60")
                outputLines.shouldContain("3212343433335755,48679.50")

            } finally {
                balances.delete()
                transactions.delete()
                output.delete()
            }
        }
    }
})