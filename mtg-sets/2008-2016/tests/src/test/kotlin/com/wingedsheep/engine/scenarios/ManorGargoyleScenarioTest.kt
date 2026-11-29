package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Manor Gargoyle (ISD #228) — "This creature has indestructible as long as it has defender.
 * {1}: Until end of turn, this creature loses defender and gains flying." The indestructible
 * grant reads defender, so it is re-checked after the activation's newer removal (CR 613.8a), and
 * per the 2013-07-01 ruling lethal damage marked while it was indestructible kills it once the
 * ability resolves.
 */
class ManorGargoyleScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Manor Gargoyle")!!.script.activatedAbilities[0].id

        fun gameWith(vararg hand: String) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Manor Gargoyle")
            .withLandsOnBattlefield(1, "Swamp", 4)
            .withLandsOnBattlefield(1, "Mountain", 2)
            .apply { hand.forEach { withCardInHand(1, it) } }
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("with defender it is indestructible and survives destruction") {
            val game = gameWith("Doom Blade")
            val gargoyle = game.findPermanent("Manor Gargoyle")!!
            game.state.projectedState.hasKeyword(gargoyle, Keyword.INDESTRUCTIBLE) shouldBe true

            withClue("cast") { game.castSpell(1, "Doom Blade", gargoyle).error shouldBe null }
            game.resolveStack()
            game.isOnBattlefield("Manor Gargoyle") shouldBe true
        }

        test("after the ability it flies, loses indestructible and can be destroyed") {
            val game = gameWith("Doom Blade")
            val gargoyle = game.findPermanent("Manor Gargoyle")!!

            val act = game.execute(ActivateAbility(game.player1Id, gargoyle, abilityId))
            withClue("activation: ${act.error}") { act.error shouldBe null }
            game.resolveStack()

            val projected = game.state.projectedState
            projected.hasKeyword(gargoyle, Keyword.DEFENDER) shouldBe false
            projected.hasKeyword(gargoyle, Keyword.FLYING) shouldBe true
            projected.hasKeyword(gargoyle, Keyword.INDESTRUCTIBLE) shouldBe false

            withClue("cast") { game.castSpell(1, "Doom Blade", gargoyle).error shouldBe null }
            game.resolveStack()
            game.isOnBattlefield("Manor Gargoyle") shouldBe false
        }

        test("lethal damage marked while indestructible destroys it once it loses defender") {
            val game = gameWith("Flame Slash")
            val gargoyle = game.findPermanent("Manor Gargoyle")!!

            withClue("cast") { game.castSpell(1, "Flame Slash", gargoyle).error shouldBe null }
            game.resolveStack()
            withClue("4 damage on an indestructible 4/4") { game.isOnBattlefield("Manor Gargoyle") shouldBe true }

            val act = game.execute(ActivateAbility(game.player1Id, gargoyle, abilityId))
            withClue("activation: ${act.error}") { act.error shouldBe null }
            game.resolveStack()
            game.isOnBattlefield("Manor Gargoyle") shouldBe false
        }
    }
}
