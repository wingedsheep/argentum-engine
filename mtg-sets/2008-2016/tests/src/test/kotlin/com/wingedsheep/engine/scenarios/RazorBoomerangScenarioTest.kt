package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Razor Boomerang: equipped creature has "{T}, Unattach Razor Boomerang: It deals 1 damage to any
 * target. Return Razor Boomerang to its owner's hand."
 *
 * Both "it" and "Return Razor Boomerang" name the granting Equipment
 * ([com.wingedsheep.sdk.scripting.targets.EffectTarget.GrantingSource]). The granter is captured
 * with its object identity, so a Boomerang flickered in response is a new object (CR 400.7): it
 * stays on the battlefield, while the damage is still dealt by the departed Boomerang.
 */
class RazorBoomerangScenarioTest : ScenarioTestBase() {

    private fun TestGame.boomerangAbilityOn(host: EntityId) =
        getLegalActions(1).mapNotNull { it.action as? ActivateAbility }.first { it.sourceId == host }

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withCardAttachedTo(1, "Razor Boomerang", "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("deals 1 damage from the Equipment and returns it, unattached, to its owner's hand") {
            val game = board().build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val boomerang = game.findPermanent("Razor Boomerang")!!

            val ability = game.boomerangAbilityOn(bears)
            game.execute(ability.copy(targets = listOf(ChosenTarget.Player(game.player2Id))))
                .error shouldBe null
            withClue("Unattach is paid as the ability is activated") {
                game.state.getEntity(boomerang)?.get<AttachedToComponent>() shouldBe null
            }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
            game.isInHand(1, "Razor Boomerang") shouldBe true
            game.findPermanent("Razor Boomerang") shouldBe null
            withClue("the creature paid {T} and stays on the battlefield") {
                game.state.getEntity(bears)?.get<TappedComponent>() shouldNotBe null
            }
        }

        test("a Boomerang flickered in response is a new object: it stays, the damage still happens") {
            val game = board()
                .withCardInHand(1, "Ghostly Flicker")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Forest")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val boomerang = game.findPermanent("Razor Boomerang")!!
            val forest = game.findPermanent("Forest")!!

            val ability = game.boomerangAbilityOn(bears)
            game.execute(ability.copy(targets = listOf(ChosenTarget.Player(game.player2Id))))
                .error shouldBe null

            // In response, flicker the (now unattached) Boomerang.
            val flicker = game.state.getHand(game.player1Id).first {
                game.state.getEntity(it)?.get<CardComponent>()?.name == "Ghostly Flicker"
            }
            game.execute(
                CastSpell(game.player1Id, flicker, listOf(ChosenTarget.Permanent(boomerang), ChosenTarget.Permanent(forest)))
            ).error shouldBe null
            game.resolveStack()

            withClue("the departed Boomerang still deals the damage, by last-known information") {
                game.getLifeTotal(2) shouldBe 19
            }
            withClue("the returned Boomerang is a different object, so it is not returned to hand") {
                game.findPermanent("Razor Boomerang") shouldNotBe null
                game.isInHand(1, "Razor Boomerang") shouldBe false
            }
        }
    }
}
