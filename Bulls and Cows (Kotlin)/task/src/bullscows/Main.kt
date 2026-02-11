package bullscows

data class GradeCounts(val bulls: Int, val cows: Int)

class InvalidInputException : Exception {
    constructor(message: String?) : super(message)
}

private const val SYMBOLS = "0123456789abcdefghijklmnopqrstuvwxyz"

fun main() {
    println("Input the length of the secret code:")
    val length = readln().toInt()
    if (length > 36) throw InvalidInputException("Error: can't generate a secret number with a length greater than 36.")
    println("Input the number of possible symbols in the code:")
    val possibleSymbols = readln().toInt()
    if (possibleSymbols < length) throw InvalidInputException("Error: it's not possible to generate a code with a length of $length with $possibleSymbols unique symbols.")
    if (possibleSymbols > 36) throw InvalidInputException("Error: maximum number of possible symbols in the code is 36 (0-9, a-z).")
    val secret = generateSecret(length, possibleSymbols)
    val range = if (possibleSymbols <= 10) {
        "0-${SYMBOLS[possibleSymbols - 1]}"
    } else {
        "0-9, a-${SYMBOLS[possibleSymbols - 1]}"
    }
    println("The secret is prepared: ${"*".repeat(length)} ($range).")
    var turn = 1
    println("Okay, let's start a game!")
    while (true) {
        println("Turn $turn:")
        val guess = readln().trim()
        val (bulls, cows) = gradeGuess(secret, guess)
        val grade = formatGrade(bulls, cows)
        println("Grade: $grade")
        if (bulls == length) {
            break
        }
        turn++
    }
    println("Congratulations! You guessed the secret code.")

}

fun generateSecret(length: Int, numOfSymbols: Int): String {
    val allowed = SYMBOLS.take(numOfSymbols).toMutableList()

    allowed.shuffle()
    return allowed.take(length).joinToString("")
}

fun gradeGuess(secret: String, guess: String): GradeCounts {
    var bulls = 0
    var cows = 0

    val secretFreq = mutableMapOf<Char, Int>()

    for (i in secret.indices) {
        if (secret[i] == guess[i]) {
            bulls++
        } else {
            secretFreq[secret[i]] = secretFreq.getOrDefault(secret[i], 0) + 1
        }
    }

    for (i in secret.indices) {
        if (secret[i] == guess[i]) continue
        val c = guess[i]
        if (secretFreq.getOrDefault(c, 0) > 0) {
            cows++
            secretFreq[c] = secretFreq[c]!! - 1
        }
    }
    return GradeCounts(bulls, cows)
}

fun formatGrade(bulls: Int, cows: Int): String =
    when {
        bulls == 0 && cows == 0 -> "None"
        bulls > 0 && cows > 0 -> "$bulls bull(s) and $cows cow(s)"
        bulls > 0 -> "$bulls bull(s)"
        else -> "$cows cow(s)"
    }