package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Hostile Realm (MOR #91) — {2}{R} Enchantment — Aura.
 *
 * "Enchant land
 *  Enchanted land has \"{T}: Target creature can't block this turn.\""
 *
 * Pins that the land, not the Aura, carries the tap ability, and that it reaches combat: the
 * targeted creature can't block while an untargeted one still can.
 */
class HostileRealmScenarioTest : ScenarioTestBase() {

    private val grantedAbilityId by lazy {
        cardRegistry.requireCard("Hostile Realm").script.staticAbilities
            .filterIsInstance<GrantActivatedAbility>().first().ability.id
    }

    init {
        context("Hostile Realm") {

            test("the enchanted land taps to stop the target creature from blocking, but not others") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardAttachedTo(1, "Hostile Realm", "Mountain")
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val mountain = game.findPermanent("Mountain")!!
                val lions = game.findPermanent("Savannah Lions")!!

                val activation = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = mountain,
                        abilityId = grantedAbilityId,
                        targets = listOf(ChosenTarget.Permanent(lions)),
                    )
                )
                withClue("activating the land's granted ability should succeed: ${activation.error}") {
                    activation.error shouldBe null
                }
                game.resolveStack()

                withClue("the tap cost taps the enchanted land") {
                    game.state.getEntity(mountain)?.has<TappedComponent>() shouldBe true
                }

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

                withClue("the targeted Savannah Lions can't block this turn") {
                    game.declareBlockers(mapOf("Savannah Lions" to listOf("Grizzly Bears"))).error shouldNotBe null
                }
                withClue("an untargeted Hill Giant still can") {
                    game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
                }
            }
        }
    }
}
