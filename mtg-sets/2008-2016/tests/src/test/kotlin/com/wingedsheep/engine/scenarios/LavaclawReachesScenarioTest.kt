package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.LavaclawReaches
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Lavaclaw Reaches: the animation grants the land an "{X}: +X/+0" ability until end of turn — an
 * X-cost activated ability granted by an effect rather than printed on the card.
 */
class LavaclawReachesScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(LavaclawReaches))
        initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.animate(land: EntityId) {
        giveMana(player1, Color.BLACK, 2)
        giveMana(player1, Color.RED, 1)
        submit(ActivateAbility(player1, land, LavaclawReaches.activatedAbilities[2].id)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.pumpId(land: EntityId): AbilityId? =
        state.grantedActivatedAbilities.firstOrNull { it.entityId == land }?.ability?.id

    test("becomes a 2/2 black and red Elemental land creature that pumps +X/+0") {
        val d = driver()
        val land = d.putLandOnBattlefield(d.player1, "Lavaclaw Reaches")
        d.pumpId(land) shouldBe null

        d.animate(land)
        val projected = d.state.projectedState
        projected.isCreature(land) shouldBe true
        projected.hasType(land, "LAND") shouldBe true
        projected.hasSubtype(land, "Elemental") shouldBe true
        projected.getColors(land) shouldBe setOf("BLACK", "RED")
        projected.getPower(land) shouldBe 2
        projected.getToughness(land) shouldBe 2

        val id = d.pumpId(land)
        id shouldNotBe null
        d.giveMana(d.player1, Color.RED, 3)
        d.submit(ActivateAbility(d.player1, land, id!!, xValue = 3)).error shouldBe null
        d.bothPass().error shouldBe null

        d.state.projectedState.getPower(land) shouldBe 5
        d.state.projectedState.getToughness(land) shouldBe 2
    }

    test("animation, pump and the granted ability all end with the turn") {
        val d = driver()
        val land = d.putLandOnBattlefield(d.player1, "Lavaclaw Reaches")
        d.animate(land)
        d.giveMana(d.player1, Color.RED, 2)
        d.submit(ActivateAbility(d.player1, land, d.pumpId(land)!!, xValue = 2)).error shouldBe null
        d.bothPass().error shouldBe null

        d.passPriorityUntil(Step.UPKEEP)
        d.state.projectedState.isCreature(land) shouldBe false
        d.pumpId(land) shouldBe null
    }
})
