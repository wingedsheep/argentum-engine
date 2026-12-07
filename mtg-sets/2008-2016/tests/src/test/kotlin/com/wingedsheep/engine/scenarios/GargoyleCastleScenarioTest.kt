package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Gargoyle Castle (M10) — {T}: Add {C}. {5}, {T}, Sacrifice it: create a 3/4 colorless Gargoyle
 * artifact creature token with flying.
 */
class GargoyleCastleScenarioTest : ScenarioTestBase() {
    private val abilities get() = cardRegistry.getCard("Gargoyle Castle")!!.activatedAbilities

    init {
        test("taps for {C}") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Gargoyle Castle")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val castle = game.findPermanent("Gargoyle Castle")!!

            val result = game.execute(ActivateAbility(game.player1Id, castle, abilities[0].id))
            withClue("mana ability should succeed: ${result.error}") { result.error shouldBe null }
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.colorless shouldBe 1
        }

        test("{5}, {T}, sacrifice: creates a 3/4 flying artifact Gargoyle token") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Gargoyle Castle")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val castle = game.findPermanent("Gargoyle Castle")!!

            val result = game.execute(ActivateAbility(game.player1Id, castle, abilities[1].id))
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.findPermanent("Gargoyle Castle") shouldBe null
            game.isInGraveyard(1, "Gargoyle Castle") shouldBe true
            val gargoyle = game.findPermanent("Gargoyle Token").shouldNotBeNull()
            val projected = game.state.projectedState
            projected.getPower(gargoyle) shouldBe 3
            projected.getToughness(gargoyle) shouldBe 4
            projected.isCreature(gargoyle) shouldBe true
            projected.hasType(gargoyle, "ARTIFACT") shouldBe true
            projected.hasSubtype(gargoyle, "Gargoyle") shouldBe true
            projected.hasKeyword(gargoyle, Keyword.FLYING) shouldBe true
            projected.getColors(gargoyle) shouldBe emptySet()
        }
    }
}
