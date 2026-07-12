fun main (args: Array<String>) {
    val balancePath = args[0]
    val transactionPath = args[1]

    val outputPath = args.getOrElse(2) { "output.csv" }

    // Probably fine to allow empty list of accounts/transactions. Likely would WARN log in real scenario
    val accounts = runCatching { parseBalances(balancePath) }
        .getOrElse {
            println("Error reading Account balances. Does file exist and is it correctly formatted CSV?")
            return
        }

    val transactions = runCatching { parseTransactions(transactionPath) }
        .getOrElse {
            println("Error reading Account Transactions. Does file exist and is it correctly formatted CSV?")
            return
        }

    val tp = InMemoryTP()

    runCatching { tp.initBalances(accounts) }
        .onFailure {
            println("Error initialising Account balances: ${it.message}")
            return
        }

    transactions.forEach { transaction ->
        runCatching { tp.process(transaction) }
            .onFailure {
                println("Error processing transaction [$transaction]: ${it.message}")
                // Let's fail immediately rather than continuing.
                return
            }
    }

    println("Successfully processed ${transactions.size} transaction(s).")

    writeBalances(outputPath, tp.getBalances().values.toList())
}