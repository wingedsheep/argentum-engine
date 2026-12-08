package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.conflux.cards.CylianSunsinger
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Cylian Sunsinger (CON #80) — "{R}{G}{W}: This creature and each other creature with the same
 * name as it get +3/+3 until end of turn." The group is every creature sharing the source's name,
 * whoever controls it, and it still forms when the source has left the battlefield before the
 * ability resolves.
 */
class CylianSunsingerScenarioTest : FunSpec({

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (guard++ < 30 && stackSize > 0) passPriority(priorityPlayer!!)
    }

    fun GameTestDriver.pt(id: EntityId): Pair<Int?, Int?> =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + CylianSunsinger)
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = d.activePlayer!!
        return Triple(d, you, d.getOpponent(you))
    }

    fun GameTestDriver.activate(you: EntityId, sunsinger: EntityId) {
        giveMana(you, Color.RED)
        giveMana(you, Color.GREEN)
        giveMana(you, Color.WHITE)
        submitSuccess(
            ActivateAbility(
                playerId = you,
                sourceId = sunsinger,
                abilityId = CylianSunsinger.activatedAbilities.single().id,
            )
        )
    }

    test("pumps itself and every same-named creature, including an opponent's, but nothing else") {
        val (d, you, opp) = setup()
        val mine = d.putCreatureOnBattlefield(you, "Cylian Sunsinger")
        val mySecond = d.putCreatureOnBattlefield(you, "Cylian Sunsinger")
        val theirs = d.putCreatureOnBattlefield(opp, "Cylian Sunsinger")
        val courser = d.putCreatureOnBattlefield(you, "Centaur Courser")

        d.activate(you, mine)
        d.resolveStack()

        d.pt(mine) shouldBe (5 to 5)
        d.pt(mySecond) shouldBe (5 to 5)
        d.pt(theirs) shouldBe (5 to 5)
        d.pt(courser) shouldBe (3 to 3)
    }

    test("a lone Sunsinger pumps just itself, until end of turn") {
        val (d, you, _) = setup()
        val mine = d.putCreatureOnBattlefield(you, "Cylian Sunsinger")

        d.activate(you, mine)
        d.resolveStack()
        d.pt(mine) shouldBe (5 to 5)

        d.passPriorityUntil(Step.UPKEEP)
        d.pt(mine) shouldBe (2 to 2)
    }

    test("if the source left the battlefield before resolution, creatures with its name still get +3/+3") {
        val (d, you, opp) = setup()
        val mine = d.putCreatureOnBattlefield(you, "Cylian Sunsinger")
        val theirs = d.putCreatureOnBattlefield(opp, "Cylian Sunsinger")

        d.activate(you, mine)
        d.moveToGraveyard(mine)
        d.resolveStack()

        d.pt(theirs) shouldBe (5 to 5)
    }
})
