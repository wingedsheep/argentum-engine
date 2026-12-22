package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.lea.cards.Pestilence
import io.kotest.matchers.shouldBe

class OgreEnforcerScenarioTest : ScenarioTestBase() {

    init {
        test("separate bolts cannot combine for lethal but one hit for four can") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Ogre Enforcer")
                .withCardsInHand(1, "Lightning Bolt", 2)
                .withCardInHand(1, "Flame Slash")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()

            val ogre = game.findPermanent("Ogre Enforcer")!!
            repeat(2) {
                game.castSpell(1, "Lightning Bolt", ogre).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Ogre Enforcer") shouldBe true

            game.castSpell(1, "Flame Slash", ogre).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Ogre Enforcer") shouldBe true
        }

        test("multiple hits from the same permanent count together") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Pestilence")
                .withCardOnBattlefield(2, "Ogre Enforcer")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .build()

            val source = game.findPermanent("Pestilence")!!
            repeat(4) {
                game.isOnBattlefield("Ogre Enforcer") shouldBe true
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = source,
                        abilityId = Pestilence.activatedAbilities.single().id
                    )
                ).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(2, "Ogre Enforcer") shouldBe true
        }
    }
}
