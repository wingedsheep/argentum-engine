package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.KherKeep
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Kher Keep (TSP #275) — Legendary Land.
 *
 *   {T}: Add {C}.
 *   {1}{R}, {T}: Create a 0/1 red Kobold creature token named Kobolds of Kher Keep.
 *
 * What the snapshot can't see is the token's *name*: left unset, the executor would call it
 * "Kobold Token" and every name-keyed card would miss it. Rohgahh of Kher Keep's anthem
 * ("creatures you control named Kobolds of Kher Keep get +2/+2") is the behavioural proof.
 */
class KherKeepScenarioTest : ScenarioTestBase() {

    /** Index 0 is the {T}: Add {C} mana ability; index 1 makes the Kobold. */
    private val makeKoboldAbilityId = KherKeep.activatedAbilities[1].id

    private fun TestGame.makeKobold() {
        val keep = findPermanent("Kher Keep")!!
        val result = execute(
            ActivateAbility(playerId = player1Id, sourceId = keep, abilityId = makeKoboldAbilityId)
        )
        withClue("activation: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    private fun setUp(withRohgahh: Boolean = false): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Kher Keep")
            .withLandsOnBattlefield(1, "Mountain", 2)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (withRohgahh) builder = builder.withCardOnBattlefield(1, "Rohgahh of Kher Keep")
        return builder.build()
    }

    init {
        test("{1}{R}, {T} creates a 0/1 red Kobold token named Kobolds of Kher Keep") {
            val game = setUp()
            game.makeKobold()

            val keep = game.findPermanent("Kher Keep")!!
            game.state.getEntity(keep)!!.has<TappedComponent>() shouldBe true
            game.findPermanents("Mountain").all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true

            val kobold = game.findPermanent("Kobolds of Kher Keep")
            withClue("the token carries its printed name") { kobold shouldNotBe null }
            game.state.getEntity(kobold!!)!!.has<TokenComponent>() shouldBe true

            val projected = game.state.projectedState
            projected.getPower(kobold) shouldBe 0
            projected.getToughness(kobold) shouldBe 1
            projected.getColors(kobold) shouldBe setOf("RED")
            projected.hasSubtype(kobold, "Kobold") shouldBe true
        }

        test("Rohgahh of Kher Keep's name-keyed anthem pumps the token") {
            val game = setUp(withRohgahh = true)
            game.makeKobold()

            val kobold = game.findPermanent("Kobolds of Kher Keep")!!
            game.state.projectedState.getPower(kobold) shouldBe 2
            game.state.projectedState.getToughness(kobold) shouldBe 3
        }
    }
}
