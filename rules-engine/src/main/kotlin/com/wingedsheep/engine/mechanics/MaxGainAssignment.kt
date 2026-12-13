package com.wingedsheep.engine.mechanics

/**
 * The most that assigning workers to jobs can gain, where each worker takes up to its capacity of
 * distinct jobs and a job takes as many workers as it has room for. Solved exactly as a maximum-gain flow
 * (repeated best augmenting path), so it stays polynomial where trying every assignment would not.
 *
 * [com.wingedsheep.engine.mechanics.combat.BlockPhaseManager] bounds with it how many blocking
 * requirements (CR 509.1c) the undecided blockers can still obey. Unlike [BipartiteMatching] it
 * weighs gains per pair, per worker and per job together, and lets several workers share a job.
 */
object MaxGainAssignment {

    private class Edge(val to: Int, var room: Int, val gain: Int)

    /**
     * @param pairGain gained by this worker taking this job, or null if it can't
     * @param workerGain gained once when the worker takes any job
     * @param jobGain gained once when the job gets any worker
     * @param jobRoom how many workers the job takes
     */
    fun <W, J> maxGain(
        workers: List<W>,
        jobs: List<J>,
        capacity: (W) -> Int,
        pairGain: (W, J) -> Int?,
        workerGain: (W) -> Int,
        jobGain: (J) -> Int,
        jobRoom: (J) -> Int = { workers.size },
    ): Int {
        val source = workers.size + jobs.size
        val sink = source + 1
        // Edges come in pairs: edge i xor 1 is the undo of edge i.
        val edges = ArrayList<Edge>()
        val outgoing = Array(sink + 1) { ArrayList<Int>() }
        fun connect(from: Int, to: Int, room: Int, gain: Int) {
            if (room <= 0) return
            outgoing[from].add(edges.size); edges.add(Edge(to, room, gain))
            outgoing[to].add(edges.size); edges.add(Edge(from, 0, -gain))
        }
        workers.forEachIndexed { w, worker ->
            val slots = minOf(capacity(worker), jobs.size)
            connect(source, w, minOf(slots, 1), workerGain(worker))
            connect(source, w, slots - 1, 0)
            jobs.forEachIndexed { j, job ->
                pairGain(worker, job)?.let { connect(w, workers.size + j, 1, it) }
            }
        }
        jobs.forEachIndexed { j, job ->
            val room = jobRoom(job)
            connect(workers.size + j, sink, minOf(room, 1), jobGain(job))
            connect(workers.size + j, sink, room - 1, 0)
        }

        var total = 0
        while (true) {
            val best = IntArray(sink + 1) { Int.MIN_VALUE }
            val arrivedBy = IntArray(sink + 1) { -1 }
            val queued = BooleanArray(sink + 1)
            val queue = ArrayDeque<Int>()
            best[source] = 0
            queue.add(source)
            while (queue.isNotEmpty()) {
                val node = queue.removeFirst()
                queued[node] = false
                for (index in outgoing[node]) {
                    val edge = edges[index]
                    if (edge.room == 0 || best[node] + edge.gain <= best[edge.to]) continue
                    best[edge.to] = best[node] + edge.gain
                    arrivedBy[edge.to] = index
                    if (!queued[edge.to]) { queued[edge.to] = true; queue.add(edge.to) }
                }
            }
            // Each path gains no more than the one before it, so the first worthless one ends it.
            if (best[sink] <= 0) return total
            total += best[sink]
            var node = sink
            while (node != source) {
                val index = arrivedBy[node]
                edges[index].room--
                edges[index xor 1].room++
                node = edges[index xor 1].to
            }
        }
    }
}
