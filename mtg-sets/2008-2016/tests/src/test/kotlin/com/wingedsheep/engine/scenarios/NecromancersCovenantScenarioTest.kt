package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.NecromancersCovenant
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Necromancer's Covenant (Alara Reborn #82) — "When this enchantment enters, exile all creature cards
 * from target player's graveyard, then create a 2/2 black Zombie creature token for each card exiled
 * this way. Zombies you control have lifelink."
 *
 * Only the targeted player's creature cards are exiled, one Zombie per card exiled, and the lifelink
 * reaches every Zombie you control — not only the tokens, and not an opponent's Zombies.
 */
class NecromancersCovenantScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(NecromancersCovenant)

        context("Necromancer's Covenant") {

            test("exiles the target player's creature cards and makes a Zombie for each") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Necromancer's Covenant")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withCardInGraveyard(2, "Savannah Lions")
                    .withCardInGraveyard(2, "Centaur Courser")
                    .withCardInGraveyard(2, "Lightning Bolt")
                    .withCardInGraveyard(1, "Centaur Courser")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Necromancer's Covenant").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.isInExile(2, "Savannah Lions") shouldBe true
                game.isInExile(2, "Centaur Courser") shouldBe true
                // A noncreature card stays, and so does the other player's graveyard.
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
                game.isInGraveyard(1, "Centaur Courser") shouldBe true

                val zombies = game.findAllPermanents("Zombie Token")
                zombies shouldHaveSize 2
                zombies.forEach { zombie ->
                    game.state.projectedState.getController(zombie) shouldBe game.player1Id
                    game.state.projectedState.hasKeyword(zombie, Keyword.LIFELINK) shouldBe true
                }
            }

            test("an empty creature graveyard makes no Zombies") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Necromancer's Covenant")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withCardInGraveyard(2, "Lightning Bolt")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Necromancer's Covenant").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.findAllPermanents("Zombie Token") shouldHaveSize 0
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
            }

            test("every Zombie you control has lifelink, and only yours") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Necromancer's Covenant")
                    .withCardOnBattlefield(1, "Black Creature", summoningSickness = false)
                    .withCardOnBattlefield(1, "Savannah Lions", summoningSickness = false)
                    .withCardOnBattlefield(2, "Black Creature")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val projected = game.state.projectedState
                val myZombie = game.findAllPermanents("Black Creature")
                    .single { projected.getController(it) == game.player1Id }
                val theirZombie = game.findAllPermanents("Black Creature")
                    .single { projected.getController(it) == game.player2Id }
                projected.hasKeyword(myZombie, Keyword.LIFELINK) shouldBe true
                projected.hasKeyword(theirZombie, Keyword.LIFELINK) shouldBe false
                projected.hasKeyword(game.findPermanent("Savannah Lions")!!, Keyword.LIFELINK) shouldBe false

                // The nontoken Zombie's combat damage gains its controller life.
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.execute(
                    DeclareAttackers(
                        game.player1Id,
                        mapOf(myZombie to game.player2Id)
                    )
                ).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)

                game.getLifeTotal(2) shouldBe 18
                game.getLifeTotal(1) shouldBe 22
            }
        }
    }
}
