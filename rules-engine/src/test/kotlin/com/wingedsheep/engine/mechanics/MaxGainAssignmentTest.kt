package com.wingedsheep.engine.mechanics

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.random.Random

/** [MaxGainAssignment] against trying every assignment on small random boards. */
class MaxGainAssignmentTest : FunSpec({

    test("matches exhaustive search") {
        val random = Random(7)
        repeat(400) { round ->
            val workers = (0 until random.nextInt(1, 4)).toList()
            val jobs = (0 until random.nextInt(1, 4)).toList()
            val capacity = workers.map { random.nextInt(0, 3) }
            val pair = workers.map { jobs.map { if (random.nextInt(4) == 0) null else random.nextInt(0, 3) } }
            val workerGain = workers.map { random.nextInt(0, 3) }
            val jobGain = jobs.map { random.nextInt(0, 4) }
            val jobRoom = jobs.map { random.nextInt(0, 4) }

            fun search(worker: Int, filled: List<Int>): Int {
                if (worker == workers.size) return filled.distinct().sumOf { jobGain[it] }
                return (0 until (1 shl jobs.size)).maxOf { mask ->
                    val taken = jobs.filter { mask and (1 shl it) != 0 }
                    if (taken.size > capacity[worker] || taken.any { job ->
                            pair[worker][job] == null || filled.count { it == job } >= jobRoom[job]
                        }) -1_000
                    else taken.sumOf { pair[worker][it]!! } + (if (taken.isEmpty()) 0 else workerGain[worker]) +
                        search(worker + 1, filled + taken)
                }
            }
            withClue("round $round: $capacity $pair $workerGain $jobGain $jobRoom") {
                MaxGainAssignment.maxGain(
                    workers, jobs, { capacity[it] }, { w, j -> pair[w][j] }, { workerGain[it] }, { jobGain[it] },
                    { jobRoom[it] },
                ) shouldBe search(0, emptyList())
            }
        }
    }
})
