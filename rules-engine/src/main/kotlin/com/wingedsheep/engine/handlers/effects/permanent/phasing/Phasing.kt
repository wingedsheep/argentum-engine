package com.wingedsheep.engine.handlers.effects.permanent.phasing

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PhasedInEvent
import com.wingedsheep.engine.core.PhasedOutEvent
import com.wingedsheep.engine.mechanics.combat.CombatRemovalHelper
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.PhaseInLock
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId

/** Both halves of the phasing event use the same pre-event snapshot (CR 702.26a). */
internal object Phasing {
    fun changeStatus(
        state: GameState,
        untapping: Set<EntityId>? = null,
        type: CardType? = null,
        locked: Boolean,
        events: MutableList<GameEvent>
    ): GameState {
        val projected = state.projectedState
        val outgoing = state.getBattlefield().filter {
            projected.hasKeyword(it, Keyword.PHASING) &&
                (type == null || projected.hasType(it, type.name)) &&
                (untapping == null || projected.getController(it) in untapping)
        }
        var result = phaseOut(state, outgoing, events)
        if (locked) return result
        for (id in state.allBattlefieldEntities()) {
            val phased = state.getEntity(id)?.get<PhasedOutComponent>() ?: continue
            if (phased.phaseInLock != null) continue
            if (untapping != null &&
                (phased.phasedOutByController !in untapping || phased.phaseInOnSourceLeaves != null)) continue
            // A spell can explicitly phase in objects outside the normal untap event. Check
            // the host, since an indirectly phased Aura follows it regardless of its own type.
            if (type != null) {
                val host = state.getEntity(phased.indirectHost ?: id)?.get<CardComponent>() ?: continue
                if (type !in host.typeLine.cardTypes) continue
            }
            result = result.updateEntity(id) { it.without<PhasedOutComponent>() }
            events.add(PhasedInEvent(id, state.getEntity(id)?.get<CardComponent>()?.name ?: "Permanent"))
        }
        return result
    }

    fun phaseOut(
        state: GameState,
        outgoing: Collection<EntityId>,
        events: MutableList<GameEvent>,
        phaseInLock: PhaseInLock? = null,
        phaseInOnSourceLeaves: EntityId? = null,
        tapOnPhaseIn: Boolean = false
    ): GameState {
        val projected = state.projectedState
        // An attachment phasing out both directly and indirectly follows its host (702.26h).
        val groups = outgoing.associateWith { collectWithAttachments(state, it) }
        val indirect = groups.values.flatMapTo(mutableSetOf()) { it.drop(1) }
        var result = state
        for ((root, group) in groups) {
            if (root in indirect) continue
            val controller = projected.getController(root) ?: continue
            for (id in group) {
                if (state.getEntity(id)?.has<PhasedOutComponent>() == true) continue
                // CR 702.26b / 506.4. A later phase-in does not restore combat status.
                result = CombatRemovalHelper.removeFromCombat(result, id)
                result = result.updateEntity(id) {
                    it.with(PhasedOutComponent(
                        phasedOutByController = controller,
                        phaseInOnSourceLeaves = phaseInOnSourceLeaves,
                        tapOnPhaseIn = tapOnPhaseIn && id == root,
                        phaseInLock = phaseInLock,
                        indirectHost = root.takeUnless { it == id }
                    ))
                }
                events.add(PhasedOutEvent(id, state.getEntity(id)?.get<CardComponent>()?.name ?: "Permanent"))
            }
        }
        return result
    }

    /** The entity plus the transitive set of permanents attached to it. */
    private fun collectWithAttachments(state: GameState, rootId: EntityId): List<EntityId> {
        val result = mutableListOf<EntityId>()
        val seen = mutableSetOf<EntityId>()
        val queue = ArrayDeque<EntityId>()
        queue.add(rootId)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            if (!seen.add(id)) continue
            result.add(id)
            val attachments = state.getEntity(id)?.get<AttachmentsComponent>()?.attachedIds ?: emptyList()
            queue.addAll(attachments)
        }
        return result
    }
}
