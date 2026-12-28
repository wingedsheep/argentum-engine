package com.wingedsheep.engine.event

import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.VotingFinishedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * The permanents that left the battlefield later in the batch of events than something entered it:
 * "return target creature card to the battlefield, then destroy all creatures".
 *
 * Whether an ability triggers on an entry is decided as the entry happens (CR 603.2, 603.6a, 603.10),
 * but triggers are only detected once the whole resolution is over, when a permanent destroyed in the
 * meantime, the entrant itself included, isn't on the battlefield to be found. This is the record of
 * who was there: which entries each departed permanent saw, and what an entrant that is gone was.
 *
 * Voting is the same: what the vote decides can remove a permanent that saw the players finish voting.
 *
 * A permanent that is on the battlefield again by then is left to the ordinary scan.
 */
internal class DepartedEntryObservers private constructor(
    /** The batch, with the snapshot an entrant left with on the entry of each one that is gone. */
    val events: List<GameEvent>,
    val visits: List<Visit>,
    /** The stays that ended later in the batch than a vote. */
    val voteVisits: List<Visit> = emptyList(),
) {
    /** One stay on the battlefield that [departure] ended, and the [entry] that began it if this batch did. */
    class Visit(
        val departure: ZoneChangeEvent,
        private val leftAt: Int,
        private val entry: ZoneChangeEvent?,
        private val enteredAt: Int,
    ) {
        val entityId: EntityId get() = departure.entityId
        val controllerId: EntityId get() = departure.lastKnown?.controllerId ?: departure.ownerId

        /** Whether it was on the battlefield for [event], the batch's [index]th: one that enters sees what enters with it. */
        fun saw(index: Int, event: GameEvent): Boolean = index < leftAt && (index >= enteredAt ||
            (entry?.simultaneousEntryGroup != null && entry.simultaneousEntryGroup == (event as? ZoneChangeEvent)?.simultaneousEntryGroup))

        /** The static abilities printed on it, as they read when it left, if it had its own abilities. */
        fun staticAbilities(state: GameState, cardRegistry: CardRegistry): List<StaticAbility> {
            val lastKnown = departure.lastKnown ?: return emptyList()
            if (lastKnown.hadHiddenText || lastKnown.lostAllAbilities) return emptyList()
            return cardDefinitionId(state)?.let(cardRegistry::getCard)?.script?.staticAbilities.orEmpty()
                .applyTextReplacement(lastKnown.textChanges)
        }

        fun cardDefinitionId(state: GameState): String? = departure.lastKnown?.cardDefinitionId ?: card(state)?.cardDefinitionId

        private fun card(state: GameState): CardComponent? =
            departure.lastKnown?.copiableCard ?: state.getEntity(entityId)?.get<CardComponent>()

        /** It as the source of [watches] triggers, enters by default: the abilities it had at [entries], those of one kind of event. */
        fun observer(
            state: GameState,
            index: TriggerIndex,
            entries: List<ZoneChangeEvent>,
            resolver: TriggerAbilityResolver,
            cardRegistry: CardRegistry,
            watches: (EventPattern) -> Boolean = ConditionalSelfGrants.Kind.ENTRY::covers,
        ): TriggerIndex.IndexedEntity? {
            val definitionId = cardDefinitionId(state) ?: return null
            val card = card(state) ?: return null
            val had = resolver.getDepartedTriggeredAbilities(departure, definitionId, state, index.statics)
            // What it had only on a condition was judged as each thing entered, not as it left.
            val frozen = entries.mapNotNull { it.selfGrantsAtEvent?.get(entityId) }
            val abilities = if (frozen.isEmpty()) had else ConditionalSelfGrants.lookBack(
                had, definitionId, frozen.flatten().distinct(), cardRegistry, ConditionalSelfGrants.Kind.ENTRY,
                departure.lastKnown?.textChanges
            )
            // One that also works where the card is now is found there.
            val elsewhere = index.outsideBattlefield.filter { it.entityId == entityId }.flatMap { it.abilities }
                .mapTo(HashSet()) { it.id }
            val watching = abilities.filter {
                Zone.BATTLEFIELD in it.activeZones && it.id !in elsewhere && watches(it.trigger)
            }
            return if (watching.isEmpty()) null else TriggerIndex.IndexedEntity(entityId, card, controllerId, watching)
        }
    }

    companion object {
        fun of(state: GameState, events: List<GameEvent>): DepartedEntryObservers {
            val firstEntry = events.indexOfFirst { it is ZoneChangeEvent && it.toZone == Zone.BATTLEFIELD }
            val firstVote = events.indexOfFirst { it is VotingFinishedEvent }
            val lastDeparture = if (firstEntry < 0 && firstVote < 0) -1
                else events.indexOfLast { it is ZoneChangeEvent && it.isBattlefieldDeparture }
            val entrySeen = firstEntry in 0..lastDeparture
            val voteSeen = firstVote in 0..lastDeparture
            if (!entrySeen && !voteSeen) {
                return DepartedEntryObservers(events, emptyList())
            }
            val battlefield = state.getBattlefield().toSet()
            val judged = events.toMutableList()
            val visits = mutableListOf<Visit>()
            val voteVisits = mutableListOf<Visit>()
            val arrivals = HashMap<EntityId, Int>()
            for ((i, event) in events.withIndex()) {
                if (event !is ZoneChangeEvent || event.entityId in battlefield) continue
                if (event.isBattlefieldDeparture) {
                    val enteredAt = arrivals.remove(event.entityId)
                    val entry = enteredAt?.let { events[it] as ZoneChangeEvent }
                    val visit = Visit(event, i, entry, enteredAt ?: 0)
                    if (entrySeen && i > firstEntry) visits += visit
                    if (voteSeen && i > firstVote) voteVisits += visit
                    if (enteredAt != null) judged[enteredAt] = entry!!.copy(lastKnown = event.lastKnown)
                } else if (event.toZone == Zone.BATTLEFIELD) arrivals[event.entityId] = i
            }
            return DepartedEntryObservers(judged, visits, voteVisits)
        }
    }
}
