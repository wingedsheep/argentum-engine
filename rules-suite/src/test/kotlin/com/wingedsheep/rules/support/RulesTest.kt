package com.wingedsheep.rules.support

import com.wingedsheep.rules.coverage.Removal
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.DraftSetup
import com.wingedsheep.sdk.core.Keyword
import io.kotest.core.spec.style.FunSpec

/**
 * Base of every spec in the suite.
 *
 * ```
 * class CombatDamageKeywordsTest : RulesTest({
 *     keyword(Keyword.TRAMPLE) {
 *         rule("702.19b", "excess damage is dealt to the defending player") {
 *             val trampler = you.controls(creature(5, 5, Keyword.TRAMPLE))
 *             val wall = opponent.controls(creature(0, 2))
 *             attack(trampler)
 *             block(wall to trampler)
 *             combatDamage()
 *             opponent.life shouldBe 17
 *         }
 *     }
 * })
 * ```
 */
abstract class RulesTest(body: RulesTest.() -> Unit) : FunSpec() {
    /** The keywords this spec is the home of. */
    val keywords = mutableListOf<String>()

    init {
        body()
    }

    /** The one place [keyword] is specified. `SuiteCoverageTest` fails on a keyword with no home, or two. */
    fun keyword(keyword: Keyword, body: Section.() -> Unit) = keyword(keyword.displayName, body)

    /** A keyword ability the SDK models without a [Keyword] constant (Cycling, Morph, Kicker, ...). */
    fun keyword(name: String, body: Section.() -> Unit) {
        keywords += name
        section(name, body)
    }

    /** A group of rules that belong together. */
    fun section(name: String, body: Section.() -> Unit) {
        val section = Section().apply(body)
        context(name) { section.rules.forEach { rule -> test(rule.title) { rule.run() } } }
    }

    /** One rule, stated as behaviour. [cr] is the Comprehensive Rules number it enforces. */
    fun rule(
        cr: String,
        behaviour: String,
        players: Int = 2,
        format: Format = Format.Standard,
        commander: CardDefinition? = null,
        body: Game.() -> Unit,
    ) {
        val rule = Rule(cr, behaviour, { Game(players, format, commander, without = it) }, body)
        test(rule.title) { rule.run() }
    }

    class Section {
        internal val rules = mutableListOf<Rule>()

        fun rule(
            cr: String,
            behaviour: String,
            players: Int = 2,
            format: Format = Format.Standard,
            commander: CardDefinition? = null,
            companion: CardDefinition? = null,
            openingHands: Boolean = false,
            alsoExisting: List<CardDefinition> = emptyList(),
            draft: DraftSetup = DraftSetup(),
            body: Game.() -> Unit,
        ) {
            rules += Rule(cr, behaviour, { Game(players, format, commander, companion, alsoExisting, openingHands, draft, without = it) }, body)
        }

        /** Something the engine's vocabulary means that no single rule states. */
        fun fact(
            behaviour: String,
            players: Int = 2,
            format: Format = Format.Standard,
            commander: CardDefinition? = null,
            alsoExisting: List<CardDefinition> = emptyList(),
            body: Game.() -> Unit,
        ) {
            rules += Rule(null, behaviour, { Game(players, format, commander, alsoExisting = alsoExisting, without = it) }, body)
        }
    }

    internal class Rule(
        cr: String?,
        behaviour: String,
        private val game: (Without?) -> Game,
        private val body: Game.() -> Unit,
    ) {
        val title = behaviour + cr?.let { " (CR $it)" }.orEmpty()

        fun run() {
            val game = game(null)
            with(game) { body(); playOutTheTurn() }
            Removal.check(game.statics) { game(it).body() }
        }
    }
}
