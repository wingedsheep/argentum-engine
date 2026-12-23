package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.mrd.cards.WeldingJar
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Molder (TSP #206) — {X}{G} Instant.
 * "Destroy target artifact or enchantment with mana value X. It can't be regenerated. You gain X life."
 */
class MolderScenarioTest : ScenarioTestBase() {

    private fun molderGame(forests: Int, opposing: String, molders: Int = 1, jar: Boolean = false): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withLandsOnBattlefield(1, "Forest", forests)
            .withCardOnBattlefield(2, opposing)
            .withLifeTotal(1, 20)
        repeat(molders) { builder.withCardInHand(1, "Molder") }
        if (jar) builder.withCardOnBattlefield(1, "Welding Jar")
        return builder
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    init {
        test("X=3 destroys a mana value 3 enchantment and gains 3 life") {
            val game = molderGame(forests = 4, opposing = "Glorious Anthem")

            game.castXSpell(1, "Molder", 3, game.findPermanent("Glorious Anthem")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
            game.getLifeTotal(1) shouldBe 23
            game.getLifeTotal(2) shouldBe 20
        }

        test("the target's mana value must be exactly X") {
            val game = molderGame(forests = 5, opposing = "Glorious Anthem")
            val anthem = game.findPermanent("Glorious Anthem")!!

            game.castXSpell(1, "Molder", 2, anthem).error shouldNotBe null
            game.castXSpell(1, "Molder", 4, anthem).error shouldNotBe null

            game.isInHand(1, "Molder") shouldBe true
            game.isOnBattlefield("Glorious Anthem") shouldBe true
        }

        test("a creature that is neither artifact nor enchantment is not a legal target") {
            val game = molderGame(forests = 3, opposing = "Grizzly Bears")

            game.castXSpell(1, "Molder", 2, game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
        }

        test("X=0 destroys a mana value 0 artifact and gains no life") {
            val game = molderGame(forests = 1, opposing = "Ornithopter")

            game.castXSpell(1, "Molder", 0, game.findPermanent("Ornithopter")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Ornithopter") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("an indestructible target survives and the life is still gained") {
            val game = molderGame(forests = 4, opposing = "Darksteel Ingot")

            game.castXSpell(1, "Molder", 3, game.findPermanent("Darksteel Ingot")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Darksteel Ingot") shouldBe true
            game.getLifeTotal(1) shouldBe 23
        }

        test("a regeneration shield doesn't save the target") {
            val game = molderGame(forests = 5, opposing = "Frogmite", jar = true)
            val frogmite = game.findPermanent("Frogmite")!!

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Welding Jar")!!,
                    abilityId = WeldingJar.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(frogmite))
                )
            ).error shouldBe null
            game.resolveStack()

            game.castXSpell(1, "Molder", 4, frogmite).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Frogmite") shouldBe true
            game.getLifeTotal(1) shouldBe 24
        }

        test("if the target is gone on resolution, no life is gained") {
            val game = molderGame(forests = 8, opposing = "Glorious Anthem", molders = 2)
            val anthem = game.findPermanent("Glorious Anthem")!!

            game.castXSpell(1, "Molder", 3, anthem).error shouldBe null
            game.castXSpell(1, "Molder", 3, anthem).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
            withClue("only the Molder that still had a legal target gained life") {
                game.getLifeTotal(1) shouldBe 23
            }
        }
    }
}
