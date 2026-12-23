package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.SkitteringMonstrosity
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Skittering Monstrosity (TSP #129) — "When you cast a creature spell, sacrifice this creature."
 */
class SkitteringMonstrosityScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + SkitteringMonstrosity)
        initMirrorMatch(deck = Deck.of("Swamp" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castBears(caster: EntityId): EntityId {
        val bears = putCardInHand(caster, "Grizzly Bears")
        giveMana(caster, Color.GREEN, 2)
        castSpell(caster, bears).error shouldBe null
        return bears
    }

    test("casting a creature spell sacrifices it before that spell resolves") {
        val d = driver()
        val monstrosity = d.putCreatureOnBattlefield(d.player1, "Skittering Monstrosity")

        val bears = d.castBears(d.player1)
        d.stackSize shouldBe 2

        d.bothPass()
        withClue("the trigger resolves while the creature spell is still on the stack") {
            d.getGraveyard(d.player1) shouldContain monstrosity
            d.getStackSpellNames() shouldBe listOf("Grizzly Bears")
        }

        d.bothPass()
        d.getCreatures(d.player1) shouldBe listOf(bears)
    }

    test("it is sacrificed even if the creature spell is countered") {
        val d = driver()
        val monstrosity = d.putCreatureOnBattlefield(d.player1, "Skittering Monstrosity")
        val counterspell = d.putCardInHand(d.player2, "Counterspell")

        val bears = d.castBears(d.player1)
        d.passPriority(d.player1)
        d.giveMana(d.player2, Color.BLUE, 2)
        d.castSpellWithTargets(d.player2, counterspell, listOf(ChosenTarget.Spell(bears))).error shouldBe null

        d.bothPass()
        d.getGraveyard(d.player1) shouldContain bears
        d.getCreatures(d.player1) shouldContain monstrosity

        d.bothPass()
        d.getGraveyard(d.player1) shouldContain monstrosity
    }

    test("a noncreature spell does not trigger it") {
        val d = driver()
        val monstrosity = d.putCreatureOnBattlefield(d.player1, "Skittering Monstrosity")

        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        d.stackSize shouldBe 1

        d.bothPass()
        d.getCreatures(d.player1) shouldContain monstrosity
    }

    test("an opponent's creature spell does not trigger it") {
        val d = driver()
        val monstrosity = d.putCreatureOnBattlefield(d.player2, "Skittering Monstrosity")

        d.castBears(d.player1)
        d.stackSize shouldBe 1

        d.bothPass()
        d.getCreatures(d.player2) shouldContain monstrosity
    }

    test("it does not trigger on its own cast, but a second copy sacrifices the first") {
        val d = driver()
        val first = d.putCardInHand(d.player1, "Skittering Monstrosity")
        d.giveMana(d.player1, Color.BLACK, 5)
        d.castSpell(d.player1, first).error shouldBe null
        d.stackSize shouldBe 1
        d.bothPass()
        d.getCreatures(d.player1) shouldBe listOf(first)

        val second = d.putCardInHand(d.player1, "Skittering Monstrosity")
        d.giveMana(d.player1, Color.BLACK, 5)
        d.castSpell(d.player1, second).error shouldBe null
        d.stackSize shouldBe 2
        d.bothPass()
        d.bothPass()
        d.getCreatures(d.player1) shouldBe listOf(second)
        d.getGraveyard(d.player1) shouldNotContain second
    }
})
