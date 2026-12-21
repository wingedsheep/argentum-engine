package com.wingedsheep.engine.triggers

import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.event.LookBackGrants
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * CR 603.10a: leaves-the-battlefield abilities look back in time, so a permanent that leaves the
 * battlefield alongside others still sees them leave — whichever zone either one went to, not only
 * when both died. A "put into a graveyard from anywhere" ability is never a leaves-the-battlefield
 * ability (CR 603.6c), so it doesn't look back, not even when its source died alongside.
 */
class SimultaneousDepartureLookBackTest : FunSpec({
    val otherArtifact = GameObjectFilter.Artifact.youControl()
    val watchesOthersDieOrExiled = card("Test Other Artifact Dies Or Exiled") {
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.or(
                Triggers.another(otherArtifact).dies(),
                Triggers.another(otherArtifact).leaves(to = Zone.EXILE)
            )
            effect = Effects.GainLife(1)
        }
    }
    val watchesOthersDie = card("Test Other Artifact Dies") {
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.another(otherArtifact).dies()
            effect = Effects.GainLife(1)
        }
    }
    val watchesOthersLeave = card("Test Other Artifact Leaves") {
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.another(otherArtifact).leaves()
            effect = Effects.GainLife(1)
        }
    }
    val watchesGraveyardFromAnywhere = card("Test Artifact To Graveyard From Anywhere") {
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.another(otherArtifact).changesZone(to = Zone.GRAVEYARD)
            effect = Effects.GainLife(1)
        }
    }
    val plainArtifact = card("Test Plain Artifact") {
        typeLine = "Artifact"
    }
    val sacrificeTwoArtifacts = card("Test Sacrifice Two Artifacts") {
        manaCost = "{0}"
        typeLine = "Instant"
        additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Artifact, count = 2))
        spell { effect = Effects.GainLife(5) }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(watchesOthersDieOrExiled, watchesOthersDie, watchesOthersLeave, watchesGraveyardFromAnywhere, plainArtifact, sacrificeTwoArtifacts))
        it.initMirrorMatch(Deck.of("Mountain" to 40))
    }

    fun departure(state: GameState, id: EntityId, owner: EntityId, destination: Zone) =
        ZoneChangeEvent(
            entityId = id,
            entityName = state.getEntity(id)!!.get<CardComponent>()!!.name,
            fromZone = Zone.BATTLEFIELD,
            toZone = destination,
            ownerId = owner,
            lastKnown = EntitySnapshot.fromProjection(id, state).copy(
                cardDefinitionId = state.getEntity(id)?.get<CardComponent>()?.cardDefinitionId,
            ),
        )

    /** Moves every permanent in [moves] off the battlefield at once; returns the triggers [watcher] fires. */
    fun detectTogether(d: GameTestDriver, watcher: EntityId, moves: List<Pair<EntityId, Zone>>) =
        d.state.let { before ->
            val events = moves.map { (id, zone) -> departure(before, id, d.player1, zone) }
            val after = moves.fold(before) { s, (id, zone) ->
                s.moveToZone(id, s.logicalZone(id)!!, ZoneKey(d.player1, zone))
            }
            d.services.triggerDetector.detectTriggers(after, events).filter { it.sourceId == watcher }
        }

    test("a watcher exiled together with another artifact sees it exiled") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDieOrExiled.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        val fired = detectTogether(d, watcher, listOf(watcher to Zone.EXILE, other to Zone.EXILE))
        fired.size shouldBe 1
        fired.single().triggerContext.triggeringEntityId shouldBe other
    }

    test("a watcher exiled while another artifact dies sees the death") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDie.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.EXILE, other to Zone.GRAVEYARD)).size shouldBe 1
    }

    test("a watcher that dies while another artifact is exiled sees the exile") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDieOrExiled.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.GRAVEYARD, other to Zone.EXILE)).size shouldBe 1
    }

    test("a bounced watcher sees another artifact bounced with it through a generic leaves trigger") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersLeave.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.HAND, other to Zone.HAND)).size shouldBe 1
    }

    test("a departure the trigger doesn't name still doesn't fire it") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDie.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.EXILE, other to Zone.EXILE)).shouldBeEmpty()
    }

    test("simultaneous deaths still look back once per other death") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDie.name)
        val a = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        val b = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.GRAVEYARD, a to Zone.GRAVEYARD, b to Zone.GRAVEYARD))
            .size shouldBe 2
    }

    test("a from-anywhere graveyard watcher that dies alongside another artifact doesn't look back") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesGraveyardFromAnywhere.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.GRAVEYARD, other to Zone.GRAVEYARD)).shouldBeEmpty()
    }

    test("a from-anywhere graveyard watcher exiled alongside a dying artifact doesn't look back either") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesGraveyardFromAnywhere.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        detectTogether(d, watcher, listOf(watcher to Zone.EXILE, other to Zone.GRAVEYARD)).shouldBeEmpty()
    }

    test("a from-anywhere graveyard watcher that stays on the battlefield still sees the death") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesGraveyardFromAnywhere.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        val fired = detectTogether(d, watcher, listOf(other to Zone.GRAVEYARD))
        fired.size shouldBe 1
        fired.single().triggerContext.triggeringEntityId shouldBe other
    }

    test("a watcher removed by an earlier instruction of the batch doesn't see a later one's departure") {
        val d = driver()
        val watcher = d.putPermanentOnBattlefield(d.player1, watchesOthersDie.name)
        val other = d.putPermanentOnBattlefield(d.player1, plainArtifact.name)
        val before = d.state
        val watcherGone = before.moveToZone(watcher, before.logicalZone(watcher)!!, ZoneKey(d.player1, Zone.GRAVEYARD))
        val after = watcherGone.moveToZone(other, watcherGone.logicalZone(other)!!, ZoneKey(d.player1, Zone.GRAVEYARD))
        // Two instructions, two events: each departure names a different look-back event.
        fun stamped(state: GameState, id: EntityId, event: Long) = departure(state, id, d.player1, Zone.GRAVEYARD).let {
            it.copy(lastKnown = it.lastKnown!!.copy(lookBackGrants = LookBackGrants(event = event)))
        }
        val events = listOf(stamped(before, watcher, 1), stamped(watcherGone, other, 2))
        d.services.triggerDetector.detectTriggers(after, events).filter { it.sourceId == watcher }.shouldBeEmpty()
        withClue("the same two departures as one event still look back") {
            val together = listOf(stamped(before, watcher, 1), stamped(watcherGone, other, 1))
            d.services.triggerDetector.detectTriggers(after, together).filter { it.sourceId == watcher }.size shouldBe 1
        }
    }

    test("a watcher sacrificed first with another artifact as one cost still sees it die") {
        val d = driver()
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val watcher = d.putPermanentOnBattlefield(me, watchesOthersDie.name)
        val other = d.putPermanentOnBattlefield(me, plainArtifact.name)
        val spell = d.putCardInHand(me, sacrificeTwoArtifacts.name)
        // The cost moves them one at a time, watcher first — still one simultaneous event.
        d.submit(
            CastSpell(me, spell, additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(watcher, other)))
        ).error shouldBe null
        var passes = 0
        while (d.state.stack.isNotEmpty() && passes++ < 6) d.bothPass()
        d.getLifeTotal(me) shouldBe 26
    }
})
