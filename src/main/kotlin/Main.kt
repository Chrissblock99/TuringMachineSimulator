package me.chriss99

import java.io.File

const val BLANK = 'B'

fun main(args: Array<String>) {
    if (args.size !in setOf(1, 2))
        throw IllegalArgumentException("One or two arguments must be passed!")

    val file = File(args[0])
    val input = if (args.size == 2) args[1] else ""

    TuringMachine(file).run(input)
}

class TuringMachine(file: File) {
    val startState: Int
    val endState: Int
    val transition: Map<Pair<Int, Char>, Triple<Int, Char, Direction>>
    init {
        val lines = file.readLines()
        startState = lines[3].toInt()
        endState = lines[4].toInt()
        transition = lines.subList(5, lines.size).associate {
            val symbols = it.split(" ")
            Pair(symbols[0].toInt(), symbols[1][0]) to Triple(symbols[2].toInt(), symbols[3][0], Direction.valueOf(symbols[4]))
        }
    }

    fun run(input: String): String {
        var tape = Tape.from(input)
        var state = startState

        println(tape.config(state))

        while (state != endState) {
            val (newState, newSymbol, direction) = transition[state to tape.symbol] ?: throw IllegalStateException("($state,${tape.symbol}) does not have a defined transition!")
            state = newState
            tape.symbol = newSymbol
            tape = direction.next(tape)

            println(tape.config(state))
        }

        return tape.output()
    }
}

enum class Direction(val next: (tape: Tape) -> Tape) {
    L(Tape::left),
    R(Tape::right),
    N({ it })
}

class Tape(var symbol: Char = BLANK, private var leftEntry: Tape? = null, private var rightEntry: Tape? = null) {
    val left get() = leftEntry ?: Tape(rightEntry = this).also { leftEntry = it }
    val right get() = rightEntry ?: Tape(leftEntry = this).also { rightEntry = it }

    fun output(): String = if (symbol != BLANK) symbol + right.output() else ""
    fun config(state: Int): String {
        var config = ""

        var current = this
        while (true)
            current = current.leftEntry ?: break
        current = Tape(rightEntry = current)

        while (true)
            current = (current.rightEntry ?: break).also { config += if (it == this) "[$state]$symbol" else it.symbol }

        return config
    }

    companion object {
        fun from(input: String) = input.foldRight(Tape()) { ch, acc -> acc.also { it.symbol = ch }.left }.right
    }
}
