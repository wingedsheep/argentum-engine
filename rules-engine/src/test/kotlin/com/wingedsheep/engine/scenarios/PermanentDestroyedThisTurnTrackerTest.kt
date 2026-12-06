package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * The per-turn destruction record behind `Conditions.PermanentDestroyedThisTurn` — each permanent a
 * spell or ability destroyed (CR 701.8a), credited to its last-known controller together with the
 * player who controlled the destroying spell or ability. A targeted destroy and a "destroy all"
 * sweep both record; a sacrifice and lethal damage (state-based, no spell or ability destroys it)
 * don't; the record clears at end of turn.
 */
class PermanentDestroyedThisTurnTrackerTest : FunSpec({
    val razeLand = card("Raze Land") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val land = target(TargetFilter.Land)
            effect = Effects.Move(land, Zone.GRAVEYARD, byDestruction = true)
        }
    }
    val razeAllLands = card("Raze All Lands") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Group.destroyAllPipeline(GameObjectFilter.Land) }
    }
    val zap = card("Zap Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(5, creature)
        }
    }
    val sacrificeLand = card("Offer a Land") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Group.sacrificeAllPipeline(GameObjectFilter.Land) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(razeLand, razeAllLands, zap, sacrificeLand))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.castAndResolve(p: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        castSpell(p, putCardInHand(p, name), targets = targets).error shouldBe null
        var guard = 0
        while ((pendingDecision != null || stackSize > 0) && guard++ < 40) {
            if (pendingDecision != null) autoResolveDecision() else bothPass()
        }
    }
    fun GameTestDriver.destroyedBy(p: EntityId): List<EntityId> =
        state.getEntity(p)?.get<PermanentsDestroyedThisTurnComponent>()?.destructions.orEmpty().map { it.destroyedBy }

    test("a targeted destroy records the permanent under its controller, with the destroyer") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val forest = d.putPermanentOnBattlefield(opp, "Forest")
        d.castAndResolve(me, "Raze Land", targets = listOf(forest))
        d.getGraveyard(opp).contains(forest) shouldBe true
        d.destroyedBy(opp) shouldContainExactly listOf(me)
        withClue("the destroyer's own record is untouched") { d.destroyedBy(me) shouldBe emptyList() }
        val record = d.state.getEntity(opp)!!.get<PermanentsDestroyedThisTurnComponent>()!!.destructions.single()
        record.permanent.typeLine!!.isLand shouldBe true
    }

    test("a destroy-all sweep records every permanent it destroys, for each controller") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, "Forest")
        d.putPermanentOnBattlefield(opp, "Forest")
        d.putPermanentOnBattlefield(opp, "Forest")
        d.castAndResolve(me, "Raze All Lands")
        d.destroyedBy(me) shouldContainExactly listOf(me)
        d.destroyedBy(opp) shouldContainExactly listOf(me, me)
    }

    test("lethal damage is state-based destruction, not destruction by a spell or ability") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val lions = d.putCreatureOnBattlefield(opp, "Savannah Lions")
        d.castAndResolve(me, "Zap Creature", targets = listOf(lions))
        d.getGraveyard(opp).contains(lions) shouldBe true
        d.destroyedBy(opp) shouldBe emptyList()
    }

    test("a sacrifice is not a destruction") {
        val d = driver(); val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Forest")
        d.castAndResolve(me, "Offer a Land")
        d.destroyedBy(me) shouldBe emptyList()
    }

    test("the record clears at end of turn") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val forest = d.putPermanentOnBattlefield(opp, "Forest")
        d.castAndResolve(me, "Raze Land", targets = listOf(forest))
        d.destroyedBy(opp) shouldContainExactly listOf(me)
        d.passPriorityUntil(Step.UPKEEP)
        d.destroyedBy(opp) shouldBe emptyList()
    }
})
