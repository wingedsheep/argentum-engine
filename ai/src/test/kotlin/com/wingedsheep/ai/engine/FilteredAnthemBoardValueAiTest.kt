package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * An anthem's board value counts the creatures it actually pumps. Time of Heroes gives +2/+2 only
 * to creatures with a level counter, so behind two vanilla Grizzly Bears it hands out nothing —
 * before [com.wingedsheep.ai.engine.knowledge.CardIntent.anthemFilter] the AI priced it as if it
 * pumped both, and would spend removal on an anthem that was doing nothing.
 */
class FilteredAnthemBoardValueAiTest : ScenarioTestBase() {

    init {
        val intents = IntentCatalog.of(cardRegistry)

        fun timeOfHeroesValue(vararg creatures: String, leveled: Int = 0): Double {
            var builder = scenario().withPlayers().withCardOnBattlefield(1, "Time of Heroes")
            creatures.forEach { builder = builder.withCardOnBattlefield(1, it) }
            val game = builder.build()
            game.findAllPermanents("Student of Warfare").take(leveled).forEach { id ->
                game.state = game.state.updateEntity(id) { c ->
                    c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.LEVEL, 1))
                }
            }
            val id = game.findPermanent("Time of Heroes")!!
            val component = game.state.getEntity(id)!!.get<CardComponent>()!!
            return BoardPresence.permanentValue(game.state, game.state.projectedState, id, component, intents)
        }

        test("the analyzer carries the anthem's group filter") {
            intents.forName("Time of Heroes")!!.anthemFilter shouldNotBe null
            intents.forName("Glorious Anthem")!!.anthemBonus shouldBe 2
        }

        test("creatures outside the filter add nothing to the anthem's value") {
            timeOfHeroesValue("Grizzly Bears", "Grizzly Bears") shouldBe (timeOfHeroesValue() plusOrMinus 1e-9)
        }

        test("only the creatures with a level counter count") {
            val unleveled = timeOfHeroesValue("Student of Warfare", "Student of Warfare")
            val oneLeveled = timeOfHeroesValue("Student of Warfare", "Student of Warfare", leveled = 1)
            val bothLeveled = timeOfHeroesValue("Student of Warfare", "Student of Warfare", leveled = 2)
            unleveled shouldBe (timeOfHeroesValue() plusOrMinus 1e-9)
            oneLeveled shouldBeGreaterThan unleveled
            bothLeveled shouldBeGreaterThan oneLeveled
        }

        fun anthemValue(anthem: String, vararg creatures: String, chosenType: String? = null): Double {
            var builder = scenario().withPlayers().withCardOnBattlefield(1, anthem)
            creatures.forEach { builder = builder.withCardOnBattlefield(1, it) }
            val game = builder.build()
            val id = game.findPermanent(anthem)!!
            if (chosenType != null) {
                game.state = game.state.updateEntity(id) { c ->
                    c.with(CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE_TYPE to ChoiceValue.TextChoice(chosenType))))
                }
            }
            val component = game.state.getEntity(id)!!.get<CardComponent>()!!
            return BoardPresence.permanentValue(game.state, game.state.projectedState, id, component, intents)
        }

        test("an unfiltered anthem still scales with every creature") {
            anthemValue("Glorious Anthem", "Grizzly Bears") shouldBeGreaterThan anthemValue("Glorious Anthem")
        }

        test("a chosen-type lord counts only the chosen type") {
            val bearsChosen = anthemValue("Vanquisher's Banner", "Grizzly Bears", "Hill Giant", chosenType = "Bear")
            val giantsChosen = anthemValue("Vanquisher's Banner", "Grizzly Bears", "Hill Giant", chosenType = "Giant")
            val elvesChosen = anthemValue("Vanquisher's Banner", "Grizzly Bears", "Hill Giant", chosenType = "Elf")
            bearsChosen shouldBe (giantsChosen plusOrMinus 1e-9)
            bearsChosen shouldBeGreaterThan elvesChosen
            elvesChosen shouldBe (anthemValue("Vanquisher's Banner", chosenType = "Elf") plusOrMinus 1e-9)
        }
    }
}
