package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Essence of the Wild (ISD #178) — {3}{G}{G}{G} 6/6 Avatar. "Creatures you control enter as a copy
 * of this creature."
 *
 * The printed entry-copy replacement's rules are pinned in `PrintedEntryCopyReplacementTest`; this
 * covers the card: Essence itself enters as its printed self, then a creature card cast and creature
 * tokens created under your control each enter as a 6/6 Essence of the Wild.
 */
class EssenceOfTheWildScenarioTest : ScenarioTestBase() {

    init {
        context("Essence of the Wild") {

            test("a cast creature and created tokens enter as 6/6 copies of Essence") {
                val game = scenario()
                    .withPlayers()
                    .withCardInHand(1, "Essence of the Wild")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Raise the Alarm")
                    .withLandsOnBattlefield(1, "Forest", 8)
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .build()

                game.castSpell(1, "Essence of the Wild").error shouldBe null
                game.resolveStack()
                val essence = game.findPermanent("Essence of the Wild")!!
                withClue("Essence of the Wild enters as itself, a 6/6") {
                    game.findPermanents("Essence of the Wild") shouldHaveSize 1
                    game.state.projectedState.getPower(essence) shouldBe 6
                    game.state.projectedState.getToughness(essence) shouldBe 6
                }

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()
                withClue("the Bears entered as a 6/6 Essence of the Wild") {
                    game.findPermanent("Grizzly Bears") shouldBe null
                    val copies = game.findPermanents("Essence of the Wild").filter { it != essence }
                    copies shouldHaveSize 1
                    game.state.projectedState.getPower(copies.single()) shouldBe 6
                    game.state.projectedState.getToughness(copies.single()) shouldBe 6
                }

                game.castSpell(1, "Raise the Alarm").error shouldBe null
                game.resolveStack()
                withClue("both Soldier tokens entered as 6/6 Essences of the Wild") {
                    val tokens = game.state.getBattlefield().filter {
                        game.state.getEntity(it)?.has<TokenComponent>() == true
                    }
                    tokens shouldHaveSize 2
                    tokens.forEach { token ->
                        game.findPermanents("Essence of the Wild").contains(token) shouldBe true
                        game.state.projectedState.getPower(token) shouldBe 6
                        game.state.projectedState.getToughness(token) shouldBe 6
                    }
                    game.findPermanents("Essence of the Wild") shouldHaveSize 4
                }

                withClue("the original Essence is unaffected") {
                    game.state.projectedState.getPower(essence) shouldBe 6
                    game.state.getEntity(essence)?.has<TokenComponent>() shouldBe false
                }
            }
        }
    }
}
