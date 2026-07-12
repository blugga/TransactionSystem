fun main (args: Array<String>) {
    val balancePath = args[0]
    val transactionPath = args[1]

    val outputPath = args.getOrElse(2) { "output.csv" }

    // Probably fine to allow empty list of accounts/transactions. Likely would WARN log in real scenario
    val accounts = parseBalances(balancePath)
    val transactions = parseTransactions(transactionPath)

    val tp = InMemoryTP()

    tp.initBalances(accounts)

    transactions.forEach { tp.process(it) }

    writeBalances(outputPath, tp.getBalances().values.toList())
}