package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.unf.UnfinitySet
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class UnfinityDiceReadingTest : FunSpec({
    val cards = UnfinitySet.cards.associateBy { it.name }
    fun tags(name: String) = CardIntentAnalyzer.analyze(cards.getValue(name)).tags

    test("a roll, a visit and a change to a roll have different purposes") {
        for (name in listOf("Atomwheel Acrobats", "Centaur of Attention", "Line Cutter")) {
            withClue(name) { tags(name) shouldContain IntentTag.ROLL_DICE }
        }
        tags("Line Cutter") shouldContain IntentTag.VISIT_ATTRACTIONS
        tags("Line Cutter") shouldNotContain IntentTag.OPEN_ATTRACTION
        tags("Centaur of Attention") shouldNotContain IntentTag.VISIT_ATTRACTIONS
        for (name in listOf("Bamboozling Beeble", "Xenosquirrels", "Vedalken Squirrel-Whacker")) {
            withClue(name) { tags(name) shouldContain IntentTag.MODIFY_DICE }
        }
        tags("Xenosquirrels") shouldNotContain IntentTag.ROLL_DICE
        for (name in listOf("Atomwheel Acrobats", "Centaur of Attention", "Line Cutter", "Bamboozling Beeble")) {
            val reading = AiReadingAudit.read(cards.getValue(name))
            withClue(reading) { reading.readFully shouldBe true }
        }
    }

    test("the grantor can help either side of a roll and waits for the chosen player to roll") {
        val beeble = cards.getValue("Bamboozling Beeble")
        val ability = beeble.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(beeble, ability) shouldBe listOf(TargetPolarity.FLEXIBLE)
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initGame(Deck.of("Mountain" to 40), Deck.of("Island" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val roller = driver.player1
        val grantor = driver.player2
        val source = driver.putPermanentOnBattlefield(grantor, beeble.name)
        val intents = IntentCatalog.of(driver.cardRegistry)
        fun hold(target: EntityId): Boolean = ExpiringGrantWindow.holds(
            driver.state, grantor, ability, intents,
            activation = ActivateAbility(grantor, source, ability.id, listOf(ChosenTarget.Player(target))),
            refuseUnspendable = true,
        )
        hold(roller) shouldBe true
        repeat(3) { driver.putLandOnBattlefield(roller, "Mountain") }
        val spell = driver.putCardInHand(roller, "Circuits Act")
        driver.castSpell(roller, spell).error shouldBe null
        hold(roller) shouldBe false
        hold(grantor) shouldBe true
    }
})
