package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.roe.cards.SplinterTwin
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Splinter Twin (ROE #165) — {2}{R}{R} Enchantment — Aura.
 *
 * "Enchant creature
 *  Enchanted creature has "{T}: Create a token that's a copy of this creature, except it has haste.
 *  Exile that token at the beginning of the next end step.""
 */
class SplinterTwinScenarioTest : ScenarioTestBase() {

    private val grantedAbilityId = SplinterTwin.staticAbilities
        .filterIsInstance<GrantActivatedAbility>().single().ability.id

    init {
        context("Splinter Twin") {

            test("the enchanted creature taps for a hasty copy of itself, exiled at the next end step") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Splinter Twin", "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val activation = game.execute(ActivateAbility(game.player1Id, bears, grantedAbilityId))
                withClue("the enchanted creature has the {T} ability: ${activation.error}") {
                    activation.error shouldBe null
                }
                game.resolveStack()

                val token = game.findPermanents("Grizzly Bears").single { it != bears }
                withClue("the copy is the creature's controller's and has haste; the original doesn't") {
                    game.state.projectedState.getController(token) shouldBe game.player1Id
                    game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
                    game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe false
                    game.state.projectedState.getPower(token) shouldBe 2
                    game.state.projectedState.getToughness(token) shouldBe 2
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                withClue("the token is exiled at the end step; the enchanted original stays") {
                    game.findPermanents("Grizzly Bears") shouldBe listOf(bears)
                    game.isOnBattlefield("Splinter Twin") shouldBe true
                }
            }

            test("on an opponent's creature, the copy is that creature's controller's") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardAttachedTo(1, "Splinter Twin", "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val activation = game.execute(ActivateAbility(game.player2Id, bears, grantedAbilityId))
                withClue("the creature's controller activates the granted ability: ${activation.error}") {
                    activation.error shouldBe null
                }
                game.resolveStack()

                val token = game.findPermanents("Grizzly Bears").single { it != bears }
                game.state.projectedState.getController(token) shouldBe game.player2Id
            }

            test("the Aura itself has no ability of its own to activate") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Splinter Twin", "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val twin = game.findPermanent("Splinter Twin")!!
                val activation = game.execute(ActivateAbility(game.player1Id, twin, grantedAbilityId))
                withClue("\"this creature\" is the enchanted creature — the Aura can't activate it") {
                    (activation.error != null) shouldBe true
                }
                game.findPermanents("Grizzly Bears").size shouldBe 1
            }
        }
    }
}
