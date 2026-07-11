fun main (args: Array<String>) {
    val balancePath = args[0]
    val transactionPath = args[1]

    val accounts = parseBalances(balancePath)
    val transactions = parseTransactions(transactionPath)

    val tp = InMemoryTP()

    tp.initBalances(accounts)

    transactions.forEach { tp.process(it) }

    writeBalances("output.csv", tp.getBalances().values.toList())
}