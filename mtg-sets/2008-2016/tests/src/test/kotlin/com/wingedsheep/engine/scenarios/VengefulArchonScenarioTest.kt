package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m11.cards.VengefulArchon
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Vengeful Archon (M11 #37) — "{X}: Prevent the next X damage that would be dealt to you this turn.
 * If damage is prevented this way, this creature deals that much damage to target player or
 * planeswalker."
 *
 * The X-point shield sits on the activator, survives across damage events until spent (ruling
 * 2010-08-15), and each prevention deals the prevented amount to the target chosen on activation.
 */
class VengefulArchonScenarioTest : FunSpec({

    val abilityId = VengefulArchon.activatedAbilities[0].id

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(VengefulArchon)
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolve() {
        var passes = 0
        while (stackSize > 0 && passes++ < 20) bothPass()
    }

    fun GameTestDriver.activate(archon: EntityId, x: Int, victim: EntityId) {
        giveColorlessMana(player1, x)
        submit(
            ActivateAbility(
                playerId = player1,
                sourceId = archon,
                abilityId = abilityId,
                targets = listOf(ChosenTarget.Player(victim)),
                xValue = x,
            )
        ).outcome shouldBe Outcome.Done
        resolve()
    }

    fun GameTestDriver.boltMe() {
        giveMana(player1, Color.RED, 1)
        castSpell(player1, putCardInHand(player1, "Lightning Bolt"), listOf(player1)).error shouldBe null
        resolve()
    }

    test("X = 2 prevents 2 of a Bolt to you and the Archon deals 2 to the target player") {
        val d = newGame()
        val archon = d.putCreatureOnBattlefield(d.player1, "Vengeful Archon")

        d.activate(archon, x = 2, victim = d.player2)
        d.boltMe()

        d.getLifeTotal(d.player1) shouldBe 19
        d.getLifeTotal(d.player2) shouldBe 18
    }

    test("the unspent part of the shield carries to the next damage this turn") {
        val d = newGame()
        val archon = d.putCreatureOnBattlefield(d.player1, "Vengeful Archon")

        d.activate(archon, x = 4, victim = d.player2)
        d.boltMe()
        d.getLifeTotal(d.player1) shouldBe 20
        d.getLifeTotal(d.player2) shouldBe 17

        // Only 1 point of shield is left: 1 prevented and reflected, 2 get through.
        d.boltMe()
        d.getLifeTotal(d.player1) shouldBe 18
        d.getLifeTotal(d.player2) shouldBe 16
    }
})
