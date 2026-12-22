package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ravenous Demon // Archdemon of Greed (DKA #71): "Sacrifice a Human: Transform this creature", then
 * "At the beginning of your upkeep, sacrifice a Human. If you can't, tap this creature and it deals 9
 * damage to you."
 */
class RavenousDemonScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Greed Test Lock") {
            manaCost = "{3}"
            typeLine = "Enchantment"
            oracleText = "Clerics you control can't be sacrificed."
            staticAbility { ability = CantBeSacrificed(GroupFilter(GameObjectFilter.Creature.withSubtype("Cleric").youControl())) }
        })

        /** The Demon already turned into the Archdemon by feeding it one Human, with [others] beside it. */
        fun transformed(vararg others: String): Pair<TestGame, EntityId> {
            var builder = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Ravenous Demon")
                .withCardOnBattlefield(1, "Elite Vanguard")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
            others.forEach { builder = builder.withCardOnBattlefield(1, it) }
            val game = builder.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            val demon = game.findPermanent("Ravenous Demon")!!
            val ability = cardRegistry.getCard("Ravenous Demon")!!.script.activatedAbilities.single()
            game.execute(
                ActivateAbility(
                    game.player1Id, demon, ability.id,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Elite Vanguard")!!))
                )
            ).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Archdemon of Greed") shouldBe true
            return game to demon
        }

        fun TestGame.resolveNextOwnUpkeep() {
            passUntilPhase(Phase.ENDING, Step.END)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            passUntilPhase(Phase.ENDING, Step.END)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            state.activePlayerId shouldBe player1Id
            resolveStack()
        }

        fun TestGame.isTapped(id: EntityId) = state.getEntity(id)?.has<TappedComponent>() == true

        test("a Human is sacrificed and nothing else happens") {
            val (game, demon) = transformed("Goldnight Commander")
            game.resolveNextOwnUpkeep()
            game.isInGraveyard(1, "Goldnight Commander") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.isTapped(demon) shouldBe false
        }

        test("with no Human it taps and deals 9 damage to you") {
            val (game, demon) = transformed("Grizzly Bears")
            game.resolveNextOwnUpkeep()
            withClue("a creature that isn't a Human doesn't feed it") { game.isOnBattlefield("Grizzly Bears") shouldBe true }
            game.getLifeTotal(1) shouldBe 11
            game.isTapped(demon) shouldBe true
        }

        test("a Human that can't be sacrificed doesn't spare you the damage") {
            val (game, demon) = transformed("Goldnight Commander", "Greed Test Lock")
            game.resolveNextOwnUpkeep()
            game.isOnBattlefield("Goldnight Commander") shouldBe true
            game.getLifeTotal(1) shouldBe 11
            game.isTapped(demon) shouldBe true
        }
    }
}
