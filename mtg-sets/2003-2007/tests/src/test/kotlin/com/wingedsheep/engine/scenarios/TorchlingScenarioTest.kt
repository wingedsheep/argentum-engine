package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.Torchling
import com.wingedsheep.mtg.sets.definitions.rav.cards.SeedsOfStrength
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Torchling (PLC #110) — its third ability, "{R}: Change the target of target spell that targets
 * only this creature."
 */
class TorchlingScenarioTest : FunSpec({

    val redirectId = Torchling.activatedAbilities[2].id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(Torchling, SeedsOfStrength))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.targetsOf(spell: EntityId) = state.getEntity(spell)!!.get<TargetsComponent>()!!.targets

    /** Player 1 casts [spell] at [targets] and passes; player 2 may respond. */
    fun GameTestDriver.cast(spell: String, targets: List<EntityId>, vararg mana: Color): EntityId {
        val card = putCardInHand(player1, spell)
        mana.forEach { giveMana(player1, it, 1) }
        castSpell(player1, card, targets).error shouldBe null
        passPriority(player1)
        return card
    }

    fun GameTestDriver.redirect(torchling: EntityId, spell: EntityId) = run {
        giveMana(player2, Color.RED, 1)
        submit(ActivateAbility(player2, torchling, redirectId, targets = listOf(ChosenTarget.Spell(spell))))
    }

    test("a Lightning Bolt aimed at Torchling is sent to a new target of its controller's choice") {
        val d = driver()
        val torchling = d.putCreatureOnBattlefield(d.player2, "Torchling")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val bolt = d.cast("Lightning Bolt", listOf(torchling), Color.RED)

        d.redirect(torchling, bolt).error shouldBe null
        d.bothPass()
        val options = (d.state.pendingDecision as SelectCardsDecision).options
        options.toSet() shouldBe setOf(bears, d.player1, d.player2)
        d.submitCardSelection(d.player2, listOf(bears)).error shouldBe null
        d.bothPass()

        d.findPermanent(d.player1, "Grizzly Bears") shouldBe null
        d.findPermanent(d.player2, "Torchling") shouldNotBe null
    }

    test("a spell aimed at another creature can't be chosen") {
        val d = driver()
        val torchling = d.putCreatureOnBattlefield(d.player2, "Torchling")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val bolt = d.cast("Lightning Bolt", listOf(bears), Color.RED)

        d.redirect(torchling, bolt).error shouldNotBe null
    }

    test("ruling: a spell that names Torchling three times changes all three to the same new target") {
        val d = driver()
        val torchling = d.putCreatureOnBattlefield(d.player2, "Torchling")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val seeds = d.cast("Seeds of Strength", List(3) { torchling }, Color.GREEN, Color.WHITE)

        d.redirect(torchling, seeds).error shouldBe null
        d.bothPass()
        d.submitCardSelection(d.player2, listOf(bears)).error shouldBe null
        d.targetsOf(seeds) shouldBe List(3) { ChosenTarget.Permanent(bears) }
        d.bothPass()

        d.state.projectedState.getPower(bears) shouldBe 5
        d.state.projectedState.getPower(torchling) shouldBe 3
    }

    test("ruling: with two of three targets on Torchling the spell can't be chosen") {
        val d = driver()
        val torchling = d.putCreatureOnBattlefield(d.player2, "Torchling")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val seeds = d.cast("Seeds of Strength", listOf(torchling, torchling, bears), Color.GREEN, Color.WHITE)

        d.redirect(torchling, seeds).error shouldNotBe null
    }

    test("ruling: with no other legal target the spell's target doesn't change") {
        val d = driver()
        val torchling = d.putCreatureOnBattlefield(d.player2, "Torchling")
        val seeds = d.cast("Seeds of Strength", List(3) { torchling }, Color.GREEN, Color.WHITE)

        d.redirect(torchling, seeds).error shouldBe null
        d.bothPass()

        d.state.pendingDecision shouldBe null
        d.targetsOf(seeds) shouldBe List(3) { ChosenTarget.Permanent(torchling) }
    }
})
