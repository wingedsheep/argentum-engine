package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Nim Deathmantle (SOM #188) — {2} Artifact — Equipment.
 *
 *   Equipped creature gets +2/+2, has intimidate, and is a black Zombie.
 *   Whenever a nontoken creature is put into your graveyard from the battlefield, you may pay {4}.
 *   If you do, return that card to the battlefield and attach this Equipment to it.
 *   Equip {4}
 *
 * Pins that "is a black Zombie" *replaces* colors and creature types (the ruling), and that the
 * paid trigger returns the dead card and moves the Deathmantle onto it — off its old host, which
 * reverts to its own colors and types.
 */
class NimDeathmantleScenarioTest : ScenarioTestBase() {

    private fun TestGame.boltHillGiant() {
        val giant = findPermanent("Hill Giant") ?: error("Hill Giant not on the battlefield")
        castSpell(1, "Lightning Bolt", giant).error shouldBe null
        resolveStack()
    }

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardAttachedTo(1, "Nim Deathmantle", "Grizzly Bears")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 5)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        context("Nim Deathmantle") {
            test("the equipped creature is a 4/4 black Zombie with intimidate, and nothing else") {
                val game = board().build()
                val bears = game.findPermanent("Grizzly Bears")!!
                val projected = game.state.projectedState

                projected.getPower(bears) shouldBe 4
                projected.getToughness(bears) shouldBe 4
                projected.hasKeyword(bears, Keyword.INTIMIDATE) shouldBe true
                withClue("black replaces green") {
                    projected.hasColor(bears, Color.BLACK) shouldBe true
                    projected.hasColor(bears, Color.GREEN) shouldBe false
                }
                withClue("Zombie replaces Bear; it is still a creature") {
                    projected.hasSubtype(bears, "Zombie") shouldBe true
                    projected.hasSubtype(bears, "Bear") shouldBe false
                    projected.isCreature(bears) shouldBe true
                }
            }

            test("paying {4} returns the creature that died and moves the Deathmantle onto it") {
                val game = board().withCardOnBattlefield(1, "Hill Giant").build()
                val nim = game.findPermanent("Nim Deathmantle")!!
                val bears = game.findPermanent("Grizzly Bears")!!

                game.boltHillGiant()
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
                game.submitManaSourcesAutoPay().error shouldBe null
                game.resolveStack()

                val giant = game.findPermanent("Hill Giant")
                withClue("Hill Giant is back on the battlefield") {
                    (giant != null) shouldBe true
                    game.findCardsInGraveyard(1, "Hill Giant").size shouldBe 0
                }
                withClue("the Deathmantle now equips the returned Giant: a 5/5 black Zombie") {
                    game.state.getEntity(nim)?.get<AttachedToComponent>()?.targetId shouldBe giant
                    val projected = game.state.projectedState
                    projected.getPower(giant!!) shouldBe 5
                    projected.getToughness(giant) shouldBe 5
                    projected.hasColor(giant, Color.BLACK) shouldBe true
                    projected.hasColor(giant, Color.RED) shouldBe false
                    projected.hasSubtype(giant, "Zombie") shouldBe true
                    projected.hasSubtype(giant, "Giant") shouldBe false
                }
                withClue("the old host reverts to a 2/2 green Bear") {
                    val projected = game.state.projectedState
                    projected.getPower(bears) shouldBe 2
                    projected.hasColor(bears, Color.GREEN) shouldBe true
                    projected.hasColor(bears, Color.BLACK) shouldBe false
                    projected.hasSubtype(bears, "Bear") shouldBe true
                    projected.hasSubtype(bears, "Zombie") shouldBe false
                }
            }

            test("declining to pay leaves the card in the graveyard and the Deathmantle where it was") {
                val game = board().withCardOnBattlefield(1, "Hill Giant").build()
                val nim = game.findPermanent("Nim Deathmantle")!!
                val bears = game.findPermanent("Grizzly Bears")!!

                game.boltHillGiant()
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.findCardsInGraveyard(1, "Hill Giant").size shouldBe 1
                game.isOnBattlefield("Hill Giant") shouldBe false
                game.state.getEntity(nim)?.get<AttachedToComponent>()?.targetId shouldBe bears
            }

            test("an opponent's creature dying does not trigger it — it goes to their graveyard") {
                val game = board().withCardOnBattlefield(2, "Hill Giant").build()

                game.boltHillGiant()

                withClue("only a creature put into *your* graveyard triggers the Deathmantle") {
                    game.hasPendingDecision() shouldBe false
                }
                game.findCardsInGraveyard(2, "Hill Giant").size shouldBe 1
            }

            test("a token creature dying does not trigger it") {
                val game = board().withCardOnBattlefield(1, "Hill Giant", isToken = true).build()

                game.boltHillGiant()

                withClue("only nontoken creatures trigger the Deathmantle") {
                    game.hasPendingDecision() shouldBe false
                }
                game.isOnBattlefield("Hill Giant") shouldBe false
            }
        }
    }
}
