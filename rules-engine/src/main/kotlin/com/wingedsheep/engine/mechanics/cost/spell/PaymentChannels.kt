package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment

/**
 * A list in [AdditionalCostPayment] that more than one of a cast's costs can draw its selection
 * from — an escape spell that also prints "exile two cards from your graveyard" (Soaring Stoneglider
 * under Underworld Breach) sends every exiled card in one `exiledCards`, and a forage cast of a
 * creature that prints "sacrifice a creature" (Bayou Groff under Osteomancer Adept) sends the Food
 * and the creature in one `sacrificedPermanents`.
 */
enum class PaymentChannel(
    val read: (AdditionalCostPayment) -> List<EntityId>,
    val write: (AdditionalCostPayment, List<EntityId>) -> AdditionalCostPayment,
) {
    EXILED({ it.exiledCards }, { p, ids -> p.copy(exiledCards = ids) }),
    SACRIFICED({ it.sacrificedPermanents }, { p, ids -> p.copy(sacrificedPermanents = ids) }),
    DISCARDED({ it.discardedCards }, { p, ids -> p.copy(discardedCards = ids) }),
    TAPPED({ it.tappedPermanents }, { p, ids -> p.copy(tappedPermanents = ids) }),
    BOUNCED({ it.bouncedPermanents }, { p, ids -> p.copy(bouncedPermanents = ids) }),
}

/**
 * One way to pay a cost, as what it takes from each [PaymentChannel]: an exact count, or `null` for
 * "any number" (collect evidence, "exile any number of cards"). An empty draw takes nothing — the
 * mana half of an either/or, or a cost paid through a field of its own.
 */
typealias Draw = Map<PaymentChannel, Int?>

/** The draws of a cost that takes nothing from a shared channel. */
val NO_DRAWS: List<Draw> = listOf(emptyMap())

/**
 * Splits a submitted payment among the costs that draw from the same [PaymentChannel], so each cost
 * validates and pays only its own share: each cost is paid in full (CR 601.2h), and one object
 * can't pay for two of them.
 *
 * The client fills a channel shared by several pickers by appending each picker's choice, so a
 * channel holds the sum of what its costs take. Which way a cost with several draws is paid — an
 * either/or's non-mana half or its mana, forage's three cards or its Food — is the one combination
 * whose counts add up to what every channel holds ([interpret]); the objects are then handed out so
 * each cost accepts its share ([apportion]).
 *
 * Costs whose channels no other cost of the cast touches keep reading the whole payment, exactly as
 * before: nothing here runs for them.
 */
internal object SharedPayment {

    /** Bound on the combinations [interpret] tries; a printed spell has a handful at most. */
    private const val MAX_COMBINATIONS = 256

    /**
     * The index into each cost's [draws] that [payment] pays, or null when no channel is shared
     * between two of [draws]' costs, or no combination accounts for the payment exactly — the
     * caller then keeps its old reading, and validation reports what is wrong.
     */
    fun interpret(draws: List<List<Draw>>, payment: AdditionalCostPayment?): IntArray? {
        if (payment == null || sharedChannels(draws).isEmpty()) return null
        val touched = draws.flatten().flatMapTo(LinkedHashSet()) { it.keys }
        var combinations = 1
        for (options in draws) {
            combinations *= options.size.coerceAtLeast(1)
            if (combinations > MAX_COMBINATIONS) return null
        }
        val choice = IntArray(draws.size)
        for (n in 0 until combinations) {
            var rest = n
            for (i in draws.indices) {
                val size = draws[i].size.coerceAtLeast(1)
                choice[i] = rest % size
                rest /= size
            }
            if (touched.all { channel -> fits(channel, draws, choice, payment) }) return choice
        }
        return null
    }

    private fun fits(channel: PaymentChannel, draws: List<List<Draw>>, choice: IntArray, payment: AdditionalCostPayment): Boolean {
        var fixed = 0
        var open = false
        for (i in draws.indices) {
            val draw = draws[i].getOrNull(choice[i]) ?: continue
            if (channel !in draw) continue
            val count = draw[channel]
            if (count == null) open = true else fixed += count
        }
        val held = channel.read(payment).size
        return if (open) held >= fixed else held == fixed
    }

    /** The channels at least two of the costs behind [draws] could draw from. */
    fun sharedChannels(draws: List<List<Draw>>): Set<PaymentChannel> {
        val users = HashMap<PaymentChannel, Int>()
        for (options in draws) {
            for (channel in options.flatMapTo(HashSet()) { it.keys }) users.merge(channel, 1, Int::plus)
        }
        return users.filterValues { it >= 2 }.keys
    }

    /**
     * Each of [costs]' share of [payment]. A cost reads the whole payment when its channels are its
     * own; otherwise its share holds, for every shared channel, only the objects handed to it —
     * chosen in the submitted order where [accepts] allows, and otherwise the first split each cost
     * accepts. With no split every cost accepts, the shares follow the submitted order, so the
     * validator names what the misfit is.
     */
    fun apportion(
        costs: List<AdditionalCost>,
        draws: List<List<Draw>>,
        payment: AdditionalCostPayment?,
        accepts: (AdditionalCost, AdditionalCostPayment) -> Boolean,
    ): List<AdditionalCostPayment?> {
        if (payment == null) return costs.map { null }
        val shared = sharedChannels(draws)
        if (shared.isEmpty()) return costs.map { payment }
        val choice = interpret(draws, payment) ?: return costs.map { payment }
        // A cost blanks only the shared channels it draws from; one that declares no draws keeps the list.
        val shares = costs.indices.map { i ->
            shared.filter { channel -> draws[i].any { channel in it } }
                .fold(payment) { acc, channel -> channel.write(acc, emptyList()) }
        }.toMutableList()
        for (channel in shared) {
            val consumers = costs.indices.filter { channel in draws[it][choice[it]] }
            val counts = consumers.map { draws[it][choice[it]][channel] }
            val entries = channel.read(payment)
            val split = split(entries, counts) { slot, picked ->
                val i = consumers[slot]
                accepts(costs[i], channel.write(shares[i], picked))
            } ?: orderedSplit(entries, counts)
            consumers.forEachIndexed { slot, i -> shares[i] = channel.write(shares[i], split[slot]) }
        }
        return shares
    }

    /** The channels [costs] share that hold the same object twice — one object can't pay twice. */
    fun repeated(draws: List<List<Draw>>, payment: AdditionalCostPayment?): Boolean =
        payment != null && sharedChannels(draws).any { channel ->
            channel.read(payment).let { it.distinct().size != it.size }
        }

    private fun orderedSplit(entries: List<EntityId>, counts: List<Int?>): List<List<EntityId>> {
        var rest = entries
        return counts.map { count ->
            val taken = if (count == null) rest else rest.take(count)
            rest = rest.drop(taken.size)
            taken
        }
    }

    /**
     * A split of [entries] into one share per count, each accepted by [accepts]; an open count takes
     * every object left. Shares are tried in submitted order first, so a well-ordered payment is
     * taken as sent.
     */
    private fun split(
        entries: List<EntityId>,
        counts: List<Int?>,
        accepts: (Int, List<EntityId>) -> Boolean,
    ): List<List<EntityId>>? {
        val result = arrayOfNulls<List<EntityId>>(counts.size)
        fun place(slot: Int, remaining: List<EntityId>): Boolean {
            if (slot == counts.size) return remaining.isEmpty()
            val count = counts[slot]
            // An open count takes what the fixed ones after it leave.
            val take = count ?: (remaining.size - counts.drop(slot + 1).sumOf { it ?: 0 })
            if (take < 0 || take > remaining.size) return false
            for (picked in combinations(remaining, take)) {
                if (!accepts(slot, picked)) continue
                result[slot] = picked
                if (place(slot + 1, remaining - picked.toSet())) return true
            }
            return false
        }
        return if (place(0, entries)) result.map { it!! } else null
    }

    /** Every [k]-subset of [items], in lexicographic order of position. */
    private fun combinations(items: List<EntityId>, k: Int): Sequence<List<EntityId>> = sequence {
        if (k == 0) { yield(emptyList()); return@sequence }
        if (k > items.size) return@sequence
        val index = IntArray(k) { it }
        while (true) {
            yield(index.map { items[it] })
            var i = k - 1
            while (i >= 0 && index[i] == items.size - k + i) i--
            if (i < 0) return@sequence
            index[i]++
            for (j in i + 1 until k) index[j] = index[j - 1] + 1
        }
    }
}
