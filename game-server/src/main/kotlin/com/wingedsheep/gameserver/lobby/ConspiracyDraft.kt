package com.wingedsheep.gameserver.lobby

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftAbility.*
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/** Only this projection, never the table or its private notes, goes over the wire. */
@Serializable
data class DraftTableView(
    val revision: Int,
    val actions: List<String>,
    val prompt: String?,
    val waitingFor: String?,
    val entries: List<String>,
    val faceUp: List<String>,
    val notes: List<String>
)

/** Information travelling with a booster, including while it waits behind another pack. */
@Serializable
data class PackHistory(
    var passedBy: EntityId? = null,
    var spy: EntityId? = null,
    var guesser: EntityId? = null,
    var guess: String? = null,
)

@Serializable
data class DraftSeat(
    val active: MutableList<DraftAbility> = mutableListOf(),
    val log: MutableList<String> = mutableListOf(),
    var current: PackHistory = PackHistory(),
    val queued: MutableList<PackHistory> = mutableListOf(),
    var count: Int = 0,
    var takenFromPack: Int = 0,
    var searcher: Boolean = false,
    val observers: MutableList<EntityId> = mutableListOf(),
    val blind: MutableList<Int> = mutableListOf(),
    var skipPacks: Int = 0,
    var skipRound: Boolean = false,
    var acquire: Boolean = false,
    var extra: Int = 0,
    var returnLibrarians: Int = 0,
    var revision: Int = 0,
) {
    @kotlinx.serialization.Transient var sentToBot: Int? = null

    fun record(message: String) {
        log.add(message)
        if (log.size > 40) log.removeAt(0)
    }
}

@Serializable
enum class DraftStep {
    REMOVE, MARK, COLOR, GUESS, SEEK, SPY, DREDGE, PICK, PASS, BROKER, OFFER, SHOW_OFFERS, ACCEPT, END
}

@Serializable
data class DraftTask(
    val step: DraftStep,
    val seat: EntityId,
    val ability: DraftAbility? = null,
    val card: String = "",
    val values: List<String> = emptyList(),
)

private data class Menu(val title: String, val options: List<String>)

/**
 * Booster draft extensions. A pick that needs input stops at a serializable task. No loop holds a
 * thread while a player decides. A pack never leaves the picker until its draft triggers finish.
 * All mutations are made under TournamentLobby.draftLock.
 */
@Serializable
class ConspiracyDraft {
    private val seats = mutableMapOf<EntityId, DraftSeat>()
    private val tasks = mutableListOf<DraftTask>()
    private val offers = mutableMapOf<EntityId, String>()
    private var tradeCard = ""
    private var choosingLast: EntityId? = null
    private var brokersStarted = false

    fun seat(id: EntityId): DraftSeat = seats.getOrPut(id) { DraftSeat() }
    val chooser get() = tasks.firstOrNull()?.seat
    fun blind(id: EntityId) = seat(id).blind.isNotEmpty()
    fun pickCount(lobby: TournamentLobby, id: EntityId): Int {
        val available = lobby.players[id]?.currentPack?.size ?: 0
        val s = seat(id)
        return minOf(available, if (s.acquire || blind(id)) 1 else lobby.picksPerRound + s.extra - s.takenFromPack)
    }

    private fun name(lobby: TournamentLobby, id: EntityId) = lobby.players.getValue(id).identity.playerName
    private fun announce(message: String) = seats.values.forEach { it.record(message) }

    private fun pool(lobby: TournamentLobby, id: EntityId) = lobby.players.getValue(id).cardPool

    /** Actions available before committing a pick. Peek choices are indexed, never sent with pack contents. */
    private fun actions(lobby: TournamentLobby, id: EntityId): List<Pair<String, () -> Unit>> = buildList {
        val s = seat(id)
        val pack = lobby.players[id]?.currentPack.orEmpty()
        fun action(a: DraftAbility, label: String, run: () -> Unit) {
            if (a in s.active) add(label to {
                s.active.remove(a)
                announce("${name(lobby, id)} used ${a.label()}.")
                run()
            })
        }
        if (!s.acquire) {
            val canFinish = seats.values.count { !it.skipRound && !it.acquire } > 1 ||
                lobby.players.values.sumOf { it.totalPackCount } == 1
            if (pack.isNotEmpty() && s.extra == 0 && s.takenFromPack == 0 && canFinish) {
                action(AGENT_OF_ACQUISITIONS, "Take this entire pack and sit out this round") { s.acquire = true }
            }
            if (pack.size + s.takenFromPack > lobby.picksPerRound + s.extra) {
                action(COGWORK_LIBRARIAN, "Take an extra card and return Cogwork Librarian") {
                    s.extra++
                    s.returnLibrarians++
                }
                action(LEOVOLDS_OPERATIVE, "Take an extra card and skip the next pack") {
                    s.extra++
                    s.skipPacks++
                }
            }
        }
        if (ILLUSIONARY_INFORMANT in s.active) for (other in lobby.getPlayerOrder()) {
            if (other != id) action(ILLUSIONARY_INFORMANT, "See ${name(lobby, other)}’s next pick") { seat(other).observers.add(id) }
        }
        if (WHISPERGEAR_SNEAK in s.active && !blind(id)) {
            for ((other, p) in lobby.players) {
                p.packQueue.forEachIndexed { index, cards ->
                    action(WHISPERGEAR_SNEAK, "Look at ${name(lobby, other)}’s queued pack ${index + 1}") {
                        s.record("Queued pack • " + cards.joinToString { it.name })
                    }
                }
                for (round in lobby.currentPackNumber + 1..lobby.boosterCount) {
                    action(WHISPERGEAR_SNEAK, "Look at ${name(lobby, other)}’s unopened pack $round") {
                        s.record("Pack $round • " + lobby.unopenedPack(other, round).joinToString { it.name })
                    }
                }
            }
        }
    }

    fun view(lobby: TournamentLobby, id: EntityId): DraftTableView {
        val s = seat(id)
        val task = tasks.firstOrNull()
        val menu = task?.takeIf { it.seat == id }?.let { menu(lobby, it) }
        val status = when {
            menu != null -> menu.title
            task != null -> null
            blind(id) && lobby.players[id]?.currentPack != null ->
                "Archdemon of Paliano • Random picks remaining ${s.blind.max()}"
            s.acquire -> "Draft the rest of this booster one card at a time"
            s.skipRound -> "Already drafted a whole pack this round"
            s.extra > 0 -> "Your extra pick is ready"
            else -> null
        }
        val choices = when {
            menu != null -> menu.options
            task != null -> emptyList()
            else -> actions(lobby, id).map { it.first } +
                if (blind(id) && lobby.players[id]?.currentPack != null) listOf("Draft a random card") else emptyList()
        }
        return DraftTableView(
            s.revision, choices, status, task?.seat?.takeIf { it != id }?.let { name(lobby, it) },
            s.log.toList(), seats.mapNotNull { (owner, other) ->
                other.active.takeIf { it.isNotEmpty() }?.let { cards ->
                    "${name(lobby, owner)} • " + cards.joinToString { it.label() }
                }
            },
            notes = publicNotes(lobby)
        )
    }

    /** Keep noted values visible even when their reveal has scrolled out of the log (CR 905.2b). */
    private fun publicNotes(lobby: TournamentLobby): List<String> = buildList {
        for ((id, player) in lobby.players) {
            for (line in player.draftNotes.publicEntries { name(lobby, it) }) {
                add("${name(lobby, id)} • $line")
            }
        }
    }

    private fun dredgers(lobby: TournamentLobby) = lobby.getPlayerOrder().filter { CANAL_DREDGER in seat(it).active && !seat(it).skipRound }
    private fun menu(lobby: TournamentLobby, task: DraftTask): Menu? {
        val (step, id, ability, card, values) = task
        return when (step) {
            DraftStep.REMOVE -> Menu("Remove $card from your draft pool?", listOf("Keep") + values.map { "Use " + DraftAbility.valueOf(it).label() })
            DraftStep.MARK -> Menu("Reveal $card for ${ability!!.label()}?", listOf("Pass", "Reveal"))
            DraftStep.SPY -> Menu("Cogwork Spy • Look at the next card drafted from this booster?", listOf("Pass", "Look"))
            DraftStep.SEEK -> Menu("Add a booster with Lore Seeker?", listOf("Pass", "Add a booster"))
            DraftStep.GUESS -> Menu("Spire Phantasm • Guess the next pick", values)
            DraftStep.COLOR -> Menu("$card • Choose an unused color for ${name(lobby, EntityId(values.first()))}",
                Color.entries.map { it.name }.filterNot { it in values.drop(1) })
            DraftStep.DREDGE -> Menu("Pass the final card to a Canal Dredger", dredgers(lobby).map { name(lobby, it) })
            DraftStep.BROKER -> Menu("Deal Broker • Reveal a card for trade", listOf("Pass") + pool(lobby, id).map { it.name })
            DraftStep.OFFER -> Menu("Offer a card for $tradeCard", listOf("Pass") + pool(lobby, id).map { it.name })
            DraftStep.ACCEPT -> Menu("Trade $tradeCard for one of these offers", listOf("Decline") + offers.map { (seat, item) -> "${name(lobby, seat)} • $item" })
            else -> null
        }
    }

    /** Each drafted card is processed separately, even for a multi-pick or Agent of Acquisitions. */
    private fun take(lobby: TournamentLobby, id: EntityId, item: String) {
        val p = lobby.players.getValue(id)
        val s = seat(id)
        val pack = p.currentPack!!.toMutableList()
        val card = pack.removeAt(pack.indexOfFirst { it.name == item })
        p.currentPack = pack
        lobby.players[id] = p.copy(cardPool = p.cardPool + card)
        val a = card.script.draftAbility
        val who = name(lobby, id)
        val drawn = "$who drafted $item."
        val trace = s.current
        s.count++
        s.takenFromPack++
        val pending = mutableListOf<DraftTask>()

        val randomPick = blind(id)
        if (randomPick) {
            s.record("Random pick • $item")
            s.blind.replaceAll { it - 1 }
            while (s.blind.remove(0)) s.active.remove(ARCHDEMON_OF_PALIANO)
        }
        for (observer in s.observers) seat(observer).record(drawn)
        s.observers.clear()
        trace.spy?.takeIf { it != id }?.let { pending.add(DraftTask(DraftStep.SPY, it, card = drawn)) }
        trace.spy = null
        trace.guesser?.let {
            val hit = trace.guess == item
            announce("${name(lobby, it)} guessed ${trace.guess}. $drawn")
            if (hit) lobby.players.getValue(it).apply { draftNotes = draftNotes.copy(guessedCorrectly = true) }
        }
        trace.guesser = null
        trace.guess = null

        val remove = s.active.distinct().filter { it == COGWORK_GRINDER || it == ANIMUS_OF_PREDATION }
        if (remove.isNotEmpty()) pending.add(DraftTask(DraftStep.REMOVE, id, card = item, values = remove.map { it.name }))
        for (ability in s.active) {
            if (ability == SMUGGLER_CAPTAIN || (card.isCreature && ability in listOf(NOBLE_BANNERET, PALIANO_VANGUARD))) {
                pending.add(DraftTask(DraftStep.MARK, id, ability, item))
            }
        }
        val reveal = a != null && a !in setOf(ARCANE_SAVANT, VOLATILE_CHIMERA, CALLER_OF_THE_UNTAMED)
        if (reveal || s.searcher) announce(drawn)
        if (s.searcher) {
            noteName(lobby, id, AETHER_SEARCHER, card)
            s.searcher = false
        }
        val actor = lobby.players.getValue(id)
        val notes = actor.draftNotes
        when (a) {
            AETHER_SEARCHER -> s.searcher = true
            COGWORK_TRACKER -> trace.passedBy?.let { actor.draftNotes = notes.copy(trackers = notes.trackers + it) }
            COGWORK_SPY -> trace.spy = id
            SPIRE_PHANTASM -> if (pack.isNotEmpty() || s.returnLibrarians > 0) {
                val guesses = if (randomPick) lobby.draftCardNames() else {
                    val returning = actor.cardPool.filter { it.script.draftAbility == COGWORK_LIBRARIAN }.take(s.returnLibrarians)
                    (pack + returning).map { it.name }.distinct()
                }
                if (guesses.isNotEmpty()) pending.add(DraftTask(DraftStep.GUESS, id, a, item, guesses))
            }
            LURKING_AUTOMATON, GARBAGE_FIRE, CUSTODI_PEACEKEEPER, PYRETIC_HUNTER -> {
                val n = maxOf(s.count, notes.highest[a] ?: 0)
                actor.draftNotes = notes.copy(highest = notes.highest + (a to n))
                announce("$who noted ${s.count} for $item.")
            }
            LORE_SEEKER -> if (lobby.canAddBooster() && seats.values.any { !it.acquire && !it.skipRound }) {
                pending.add(DraftTask(DraftStep.SEEK, id))
            }
            PALIANO_THE_HIGH_CITY, REGICIDE -> {
                val order = lobby.getPlayerOrder()
                val right = order[(order.indexOf(id) + order.size - 1) % order.size]
                pending.add(DraftTask(DraftStep.COLOR, right, a, item, listOf(id.value)))
            }
            ARCHDEMON_OF_PALIANO -> {
                s.active.add(a)
                s.blind.add(3)
                // Even a previously selected second pick now has to be random.
                tasks.removeAll { it.step == DraftStep.PICK }
            }
            ARCANE_SAVANT, VOLATILE_CHIMERA, CALLER_OF_THE_UNTAMED, null -> Unit
            else -> s.active.add(a)
        }
        // Reveal-and-note effects still see a card that is removed as it is drafted.
        tasks.addAll(0, pending.sortedBy { it.step == DraftStep.REMOVE })
    }

    private fun noteName(lobby: TournamentLobby, id: EntityId, a: DraftAbility, card: CardDefinition) {
        val p = lobby.players.getValue(id)
        val n = p.draftNotes
        val types = if (a != PALIANO_VANGUARD) emptySet() else if (card.hasKeyword(Keyword.CHANGELING)) {
            Subtype.ALL_CREATURE_TYPES.toSet()
        } else card.typeLine.subtypes.map { it.value }.intersect(Subtype.ALL_CREATURE_TYPES.toSet())
        p.draftNotes = n.copy(
            names = n.names + (a to (n.names[a].orEmpty() + card.name)),
            creatureTypes = n.creatureTypes + types,
        )
    }

    private fun resolve(lobby: TournamentLobby, task: DraftTask, index: Int) {
        val (step, id, ability, item, values) = task
        val p = lobby.players.getValue(id)
        val s = seat(id)
        val n = p.draftNotes
        when (step) {
            DraftStep.PICK -> take(lobby, id, item)
            DraftStep.SPY -> if (index != 0) s.record(item)
            DraftStep.REMOVE -> if (index != 0) {
                val a = DraftAbility.valueOf(values[index - 1])
                val card = p.cardPool.last { it.name == item }
                val keywords = if (a == ANIMUS_OF_PREDATION && card.isCreature) card.keywords else emptySet()
                p.draftNotes = n.copy(
                    removed = n.removed + (a to (n.removed[a].orEmpty() + item)),
                    creatureKeywords = n.creatureKeywords + keywords
                )
                // A removed face-up card leaves the drafted pile (CR 905.2c).
                card.script.draftAbility?.let { removed ->
                    s.active.lastIndexOf(removed).takeIf { it >= 0 }?.let { s.active.removeAt(it) }
                    if (removed == ARCHDEMON_OF_PALIANO) s.blind.removeAt(s.blind.lastIndex)
                }
                lobby.players[id] = p.copy(cardPool = p.cardPool.dropLast(1))
                if (a == ANIMUS_OF_PREDATION) announce("${name(lobby, id)} removed $item face up.")
                else announce("${name(lobby, id)} removed a card face down.")
            }
            DraftStep.MARK -> if (index != 0) {
                val a = requireNotNull(ability)
                val card = p.cardPool.last { it.name == item }
                s.active.remove(a)
                noteName(lobby, id, a, card)
                announce("${name(lobby, id)} revealed $item for ${a.label()}.")
            }
            DraftStep.SEEK -> if (index != 0) {
                p.packQueue.add(0, lobby.extraBooster())
                s.queued.add(0, PackHistory())
                announce("${name(lobby, id)} added a booster.")
            }
            DraftStep.COLOR -> {
                val a = requireNotNull(ability)
                val selected = menu(lobby, task)!!.options[index]
                val owner = EntityId(values.first())
                val drafter = lobby.players.getValue(owner)
                val notes = drafter.draftNotes
                drafter.draftNotes = notes.copy(colors = notes.colors + (a to (notes.colors[a].orEmpty() + Color.valueOf(selected))))
                announce("${name(lobby, id)} chose ${selected.lowercase()} for $item.")
                if (values.size < 3) {
                    val order = lobby.getPlayerOrder()
                    val next = if (values.size == 1) owner else order[(order.indexOf(owner) + 1) % order.size]
                    tasks.add(0, task.copy(seat = next, values = values + selected))
                }
            }
            DraftStep.GUESS -> {
                s.current.guesser = id
                s.current.guess = values[index]
            }
            DraftStep.DREDGE -> choosingLast = dredgers(lobby)[index]
            DraftStep.PASS -> pass(lobby, id)
            DraftStep.BROKER -> if (index != 0) {
                tradeCard = p.cardPool[index - 1].name
                announce("${name(lobby, id)} offered $tradeCard.")
                offers.clear()
                val bidders = lobby.getPlayerOrder().filter { it != id }
                tasks.addAll(0, bidders.map { DraftTask(DraftStep.OFFER, it) } + listOf(
                    DraftTask(DraftStep.SHOW_OFFERS, id), DraftTask(DraftStep.ACCEPT, id)
                ))
            }
            DraftStep.OFFER -> if (index != 0) offers[id] = p.cardPool[index - 1].name
            // Reveal all bids together so no later bidder can see the earlier choices.
            DraftStep.SHOW_OFFERS -> offers.forEach { (bidder, offer) ->
                announce("${name(lobby, bidder)} offered $offer.")
            }
            DraftStep.ACCEPT -> if (index != 0) {
                val (other, offer) = offers.entries.elementAt(index - 1)
                val q = lobby.players.getValue(other)
                val give = p.cardPool.first { it.name == tradeCard }
                val get = q.cardPool.first { it.name == offer }
                lobby.players[id] = p.exchange(give, get, q.draftNotes)
                lobby.players[other] = q.exchange(get, give, p.draftNotes)
                announce("${name(lobby, id)} traded $tradeCard for $offer.")
            }
            DraftStep.END -> lobby.closeDraftRound()
        }
    }

    /** Deal Broker exchanges the noted information as well as the card. Remaining copies
     * still share the original notes. An exchange isn't itself a draft pick. */
    private fun LobbyPlayerState.exchange(give: CardDefinition, get: CardDefinition, from: DraftNotes): LobbyPlayerState {
        val pool = cardPool - give
        var n = draftNotes
        val old = give.script.draftAbility
        if (old != null && pool.none { it.script.draftAbility == old }) {
            n = n.copy(
                names = n.names - old, colors = n.colors - old,
                highest = n.highest - old, removed = n.removed - old,
                trackers = if (old == COGWORK_TRACKER) emptySet() else n.trackers,
                guessedCorrectly = old != SPIRE_PHANTASM && n.guessedCorrectly,
                creatureTypes = if (old == PALIANO_VANGUARD) emptySet() else n.creatureTypes,
                creatureKeywords = if (old == ANIMUS_OF_PREDATION) emptySet() else n.creatureKeywords,
            )
        }
        val a = get.script.draftAbility
        if (a != null) {
            from.names[a]?.let { n = n.copy(names = n.names + (a to (n.names[a].orEmpty() + it))) }
            from.colors[a]?.let { n = n.copy(colors = n.colors + (a to (n.colors[a].orEmpty() + it))) }
            from.highest[a]?.let { n = n.copy(highest = n.highest + (a to maxOf(it, n.highest[a] ?: 0))) }
            from.removed[a]?.let { n = n.copy(removed = n.removed + (a to (n.removed[a].orEmpty() + it))) }
            n = when (a) {
                COGWORK_TRACKER -> n.copy(trackers = n.trackers + from.trackers)
                SPIRE_PHANTASM -> n.copy(guessedCorrectly = n.guessedCorrectly || from.guessedCorrectly)
                PALIANO_VANGUARD -> n.copy(creatureTypes = n.creatureTypes + from.creatureTypes)
                ANIMUS_OF_PREDATION -> n.copy(creatureKeywords = n.creatureKeywords + from.creatureKeywords)
                else -> n
            }
        }
        return copy(cardPool = pool + get, draftNotes = n)
    }

    private fun pass(lobby: TournamentLobby, id: EntityId) {
        val s = seat(id)
        val p = lobby.players.getValue(id)
        val rest = p.currentPack.orEmpty().toMutableList()
        if (rest.isNotEmpty() && (s.acquire || s.takenFromPack < lobby.picksPerRound + s.extra)) return
        if (s.acquire) {
            s.acquire = false
            s.skipRound = true
        }
        repeat(s.returnLibrarians) {
            val returned = lobby.players.getValue(id)
            val librarian = returned.cardPool.first { it.script.draftAbility == COGWORK_LIBRARIAN }
            rest.add(librarian)
            lobby.players[id] = returned.copy(cardPool = returned.cardPool - librarian)
        }
        s.returnLibrarians = 0
        s.extra = 0
        val picker = lobby.players.getValue(id)
        picker.currentPack = rest
        val eligible = if (rest.size == 1) dredgers(lobby) else emptyList()
        if (eligible.size > 1 && choosingLast == null) {
            tasks.addAll(0, listOf(DraftTask(DraftStep.DREDGE, id), DraftTask(DraftStep.PASS, id)))
            return
        }
        val history = s.current
        s.takenFromPack = 0
        picker.currentPack = null
        s.current = PackHistory()
        if (rest.isNotEmpty()) {
            val target = choosingLast ?: eligible.singleOrNull() ?: lobby.getNextPlayerInPassDirection(id)
            choosingLast = null
            enqueue(lobby, id, target, rest, history)
        }
        activateQueued(lobby, id)
        if (lobby.players.values.all { it.totalPackCount == 0 }) {
            if (lobby.currentPackNumber == lobby.boosterCount && !brokersStarted) {
                brokersStarted = true
                for (owner in lobby.getPlayerOrder().shuffled()) {
                    repeat(seat(owner).active.count { it == DEAL_BROKER }) { tasks.add(DraftTask(DraftStep.BROKER, owner)) }
                }
            }
            tasks.add(DraftTask(DraftStep.END, id))
        }
    }

    private fun enqueue(lobby: TournamentLobby, from: EntityId, to: EntityId, cards: List<CardDefinition>, history: PackHistory) {
        history.passedBy = from
        lobby.players.getValue(to).packQueue.add(cards)
        seat(to).queued.add(history)
        activateQueued(lobby, to)
    }

    private fun activateQueued(lobby: TournamentLobby, id: EntityId) {
        val s = seat(id)
        val p = lobby.players.getValue(id)
        while (p.currentPack == null && p.packQueue.isNotEmpty()) {
            val cards = p.packQueue.removeAt(0)
            val trace = s.queued.removeAt(0)
            if (s.skipRound || s.skipPacks > 0) {
                if (s.skipPacks > 0) s.skipPacks--
                if (!blind(id)) s.record("Passed without picking • " + cards.joinToString { it.name })
                enqueue(lobby, id, lobby.getNextPlayerInPassDirection(id), cards, trace)
            } else {
                p.currentPack = cards
                s.current = trace
                s.revision++
            }
        }
    }

    fun startRound(lobby: TournamentLobby) {
        for (id in lobby.players.keys) {
            val s = seat(id)
            s.count = 0
            s.current = PackHistory()
            s.queued.clear()
            s.skipRound = false
            s.revision++
        }
        for (id in lobby.players.keys) {
            val p = lobby.players.getValue(id)
            if (seat(id).skipPacks > 0 && p.currentPack != null) {
                seat(id).skipPacks--
                val cards = p.currentPack!!
                p.currentPack = null
                if (!blind(id)) seat(id).record("Passed without picking • " + cards.joinToString { it.name })
                enqueue(lobby, id, lobby.getNextPlayerInPassDirection(id), cards, PackHistory())
                activateQueued(lobby, id)
            }
        }
    }

    fun submit(
        lobby: TournamentLobby,
        id: EntityId,
        names: List<String>,
        action: Int?,
        revision: Int?,
        timeout: Boolean = false,
    ): PickResult {
        val player = lobby.players.getValue(id)
        val s = seat(id)
        if (revision != null && revision != s.revision) return PickResult.Error("This draft choice has changed")
        // Optional actions can change while another player picks (a queue shifts, for example).
        // Reject a late click rather than acting on the new option at the same index.
        val menus = seats.filterValues { AGENT_OF_ACQUISITIONS in it.active || WHISPERGEAR_SNEAK in it.active }
            .keys.associateWith { owner -> actions(lobby, owner).map { it.first } }
        val before = lobby.currentPackNumber
        val task = tasks.firstOrNull()
        val picked = mutableListOf<CardDefinition>()
        if (task != null) {
            if (task.seat != id) return PickResult.Error("Waiting for another player")
            val index = if (timeout) 0 else action ?: return PickResult.Error("Complete the draft decision")
            if (index !in menu(lobby, task)!!.options.indices) return PickResult.Error("Invalid draft choice")
            tasks.removeAt(0)
            resolve(lobby, task, index)
        } else {
            val options = actions(lobby, id)
            if (action != null && action in options.indices) {
                options[action].second()
            } else {
                val pack = player.currentPack ?: return PickResult.Error("No pack available")
                val count = pickCount(lobby, id)
                if (action != null && (!blind(id) || action != options.size)) return PickResult.Error("Invalid draft choice")
                val request = when {
                    blind(id) -> listOf(pack.random().name)
                    timeout -> pack.take(count).map { it.name }
                    else -> names
                }
                if (request.size != count || count == 0) return PickResult.Error("Choose $count card(s)")
                val copy = pack.toMutableList()
                for (item in request) {
                    val index = copy.indexOfFirst { it.name == item }
                    if (index < 0) return PickResult.Error("Card not in pack")
                    picked.add(copy.removeAt(index))
                }
                tasks.addAll(request.map { DraftTask(DraftStep.PICK, id, card = it) })
                tasks.add(DraftTask(DraftStep.PASS, id))
            }
        }

        while (tasks.isNotEmpty()) {
            val next = tasks.first()
            val options = menu(lobby, next)
            val human = !lobby.players.getValue(next.seat).identity.isAi
            if (options != null && options.options.size > 1 && human) break
            tasks.removeAt(0)
            val index = when (next.step) {
                DraftStep.MARK, DraftStep.SEEK, DraftStep.SPY -> 1
                DraftStep.COLOR, DraftStep.GUESS -> options!!.options.indices.random()
                else -> 0
            }
            resolve(lobby, next, index)
        }
        s.revision++
        chooser?.let { seat(it).revision++ }
        for ((owner, previous) in menus) {
            if (owner != id && actions(lobby, owner).map { it.first } != previous) seat(owner).revision++
        }
        return PickResult.Success(
            pickedCards = picked,
            totalPicked = pool(lobby, id).size,
            playerPackCounts = lobby.getPlayerPackCounts(),
            newPackRound = before != lobby.currentPackNumber,
            draftComplete = lobby.state == LobbyState.DECK_BUILDING,
        )
    }
}
