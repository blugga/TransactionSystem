import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.shouldBe
import java.nio.file.Files

class CSVHelperSuite : DescribeSpec({
    context("CSVHelper") {
        it("can parse balances to total cents format") {
            val tempFile = Files.createTempFile("tp_csv_tests", ".csv").toFile()
            try {
                val fileContent = """
                    1111111111111111,100.00
                    2222222222222222,77.77
                """.trimIndent()
                tempFile.writeText(fileContent)
                tempFile.shouldExist()

                val accounts = parseBalances(tempFile.path)
                accounts shouldBe listOf(
                    Account("1111111111111111", 10000),
                    Account("2222222222222222", 7777),
                )

            } finally {
                tempFile.delete()
            }
        }
        it("can parse transactions to total cents format") {
            val tempFile = Files.createTempFile("tp_csv_tests", ".csv").toFile()
            try {
                val fileContent = """
                    1111111111111111,2222222222222222,12.34
                    2222222222222222,1111111111111111,567.89
                """.trimIndent()
                tempFile.writeText(fileContent)
                tempFile.shouldExist()

                val transactions = parseTransactions(tempFile.path)
                transactions shouldBe listOf(
                    Transaction("1111111111111111", "2222222222222222", 1234),
                    Transaction("2222222222222222", "1111111111111111", 56789)
                )

            } finally {
                tempFile.delete()
            }

        }
        it("can write output in dollar format") {
            val tempFile = Files.createTempFile("tp_csv_tests", ".csv").toFile()
            try {
                val accounts = listOf(
                    Account("1111111111111111", 10000),
                    Account("2222222222222222", 7777),
                )

                val tempFile = Files.createTempFile("tp_csv_tests", ".csv").toFile()

                writeBalances(tempFile.path, accounts)

                tempFile.readText() shouldBe """
                1111111111111111,100.00
                2222222222222222,77.77

            """.trimIndent()
            } finally {
                tempFile.delete()
            }
        }
    }
})
