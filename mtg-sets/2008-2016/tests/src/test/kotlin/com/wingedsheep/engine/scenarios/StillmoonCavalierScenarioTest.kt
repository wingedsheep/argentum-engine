package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.StillmoonCavalier
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Stillmoon Cavalier (EVE #95) — {1}{W/B}{W/B} Creature — Zombie Knight 2/1.
 *
 *   Protection from white and from black
 *   {W/B}: This creature gains flying until end of turn.
 *   {W/B}: This creature gains first strike until end of turn.
 *   {W/B}{W/B}: This creature gets +1/+0 until end of turn.
 */
class StillmoonCavalierScenarioTest : ScenarioTestBase() {

    init {
        test("can't be targeted by white or black spells, but can by red ones") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Stillmoon Cavalier")
                .withLandsOnBattlefield(2, "Plains", 1)
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInHand(2, "Swords to Plowshares")
                .withCardInHand(2, "Last Gasp")
                .withCardInHand(2, "Shock")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cavalier = game.findPermanent("Stillmoon Cavalier")!!
            withClue("protection from white") {
                game.castSpell(2, "Swords to Plowshares", cavalier).error shouldNotBe null
            }
            withClue("protection from black") {
                game.castSpell(2, "Last Gasp", cavalier).error shouldNotBe null
            }
            withClue("no protection from red") {
                game.castSpell(2, "Shock", cavalier).error shouldBe null
            }
        }

        test("hybrid activations grant flying, first strike and +1/+0") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Stillmoon Cavalier")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cavalier = game.findPermanent("Stillmoon Cavalier")!!
            for (ability in StillmoonCavalier.activatedAbilities) {
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = cavalier,
                        abilityId = ability.id,
                    )
                ).error shouldBe null
                game.resolveStack()
            }

            withClue("flying, first strike, and a 3/1") {
                game.state.projectedState.hasKeyword(cavalier, Keyword.FLYING) shouldBe true
                game.state.projectedState.hasKeyword(cavalier, Keyword.FIRST_STRIKE) shouldBe true
                game.state.projectedState.getPower(cavalier) shouldBe 3
                game.state.projectedState.getToughness(cavalier) shouldBe 1
            }
        }
    }
}
