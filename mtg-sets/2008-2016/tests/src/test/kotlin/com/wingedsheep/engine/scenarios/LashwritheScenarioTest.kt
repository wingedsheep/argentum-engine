package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Lashwrithe (NPH #143) — {4} Artifact — Equipment.
 *
 *   Living weapon
 *   Equipped creature gets +1/+1 for each Swamp you control.
 *   Equip {B/P}{B/P}
 */
class LashwritheScenarioTest : ScenarioTestBase() {

    private val equipAbilityId =
        cardRegistry.getCard("Lashwrithe")!!.activatedAbilities.first { it.isEquipAbility }.id

    init {
        context("Lashwrithe") {

            test("living weapon Germ gets the Swamp bonus; equipping for 4 life moves it and the Germ dies") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Lashwrithe")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Lashwrithe")
                withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                val lashwrithe = game.findPermanent("Lashwrithe")!!
                val germ = game.findPermanent("Phyrexian Germ Token")
                germ shouldNotBe null
                game.state.getEntity(lashwrithe)?.get<AttachedToComponent>()?.targetId shouldBe germ
                game.state.projectedState.getPower(germ!!) shouldBe 4
                game.state.projectedState.getToughness(germ) shouldBe 4

                val bears = game.findPermanent("Grizzly Bears")!!
                val equip = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = lashwrithe,
                        abilityId = equipAbilityId,
                        targets = listOf(ChosenTarget.Permanent(bears)),
                        paymentStrategy = PaymentStrategy.Explicit(
                            manaAbilitiesToActivate = emptyList(),
                            phyrexianLifePayments = listOf(Color.BLACK, Color.BLACK)
                        )
                    )
                )
                withClue("Equip should succeed: ${equip.error}") { equip.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 16
                game.state.getEntity(lashwrithe)?.get<AttachedToComponent>()?.targetId shouldBe bears
                game.state.projectedState.getPower(bears) shouldBe 6
                game.state.projectedState.getToughness(bears) shouldBe 6
                withClue("the unequipped 0/0 Germ dies") {
                    game.findPermanent("Phyrexian Germ Token") shouldBe null
                }
            }

            test("counts your lands with the Swamp subtype, not an opponent's or your other lands") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Lashwrithe", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withLandsOnBattlefield(2, "Swamp", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 4
            }

            test("on an opponent's creature it still counts its own controller's Swamps") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardAttachedTo(1, "Lashwrithe", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withLandsOnBattlefield(2, "Swamp", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 3
                game.state.projectedState.getToughness(bears) shouldBe 3
            }

            test("a land that Urborg, Tomb of Yawgmoth makes a Swamp is counted") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Lashwrithe", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardOnBattlefield(1, "Urborg, Tomb of Yawgmoth")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                withClue("2/2 + Forest and Urborg itself") {
                    game.state.projectedState.getPower(bears) shouldBe 4
                    game.state.projectedState.getToughness(bears) shouldBe 4
                }
            }
        }
    }
}
