package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Rise of the Eldrazi's levelers.
 *
 * A leveler's striation is a condition-gated static that grants the creature itself an ability
 * ("LEVEL 2-3 … '{U}{U}, {T}: Copy target instant or sorcery spell'"). The intent reader read such
 * self-grants only as mana abilities, so Echo Mage, Enclave Cryptologist and Lighthouse
 * Chronologist read "abilities not recognised" — read as if printed, they are what they do.
 *
 * Their payoffs — "each creature you control with a level counter on it" (Time of Heroes), "as
 * long as you control a creature with three or more level counters on it" (Champion's Drake) —
 * read no synergy: a level counter is no printed trait. Level counters come from level up, so
 * they ask for the deck's levelers.
 */
class LevelerReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("an ability a leveler grants itself reads as if printed") {
            mapOf(
                "Echo Mage" to IntentTag.SPELL_COPY,
                "Enclave Cryptologist" to IntentTag.DRAW,
                "Lighthouse Chronologist" to IntentTag.EXTRA_TURN,
            ).forEach { (name, tag) ->
                withClue("$name's striation grants it $tag") {
                    intents.forName(name)!!.tags shouldContain tag
                }
            }
        }

        test("a trigger a leveler grants itself reads as if printed, whatever its polarity") {
            // Lord of Shatterskull Pass's LEVEL 6+ attack trigger sweeps the defending player's
            // creatures — the same trigger Swathcutter Giant prints, so it reads the same tags.
            val printed = intents.forName("Swathcutter Giant")!!.tags
            printed.shouldNotBeEmpty()
            val granted = intents.forName("Lord of Shatterskull Pass")!!.tags
            printed.forEach { tag ->
                withClue("Lord of Shatterskull Pass's striation trigger reads $tag") { granted shouldContain tag }
            }
        }

        test("a level-counter payoff asks for levelers") {
            val leveler = cardRegistry.requireCard("Student of Warfare")
            val vanilla = cardRegistry.requireCard("Glory Seeker")
            listOf("Time of Heroes", "Champion's Drake").forEach { name ->
                val asks = SynergyAxes.of(cardRegistry.requireCard(name)).asks
                withClue("$name asks for the cards that put level counters") {
                    asks.shouldNotBeEmpty()
                    asks.any { PrintedFilter.matches(leveler, it.filter) == true } shouldBe true
                    asks.any { PrintedFilter.matches(vanilla, it.filter) == true } shouldBe false
                }
            }
        }
    }
}
