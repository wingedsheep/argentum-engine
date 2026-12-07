package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain

/**
 * "Choose up to seven face-up exiled cards you own. Exile all the cards from your library, then put
 * the chosen cards on top of your library" (Mirror of Fate) is a pipeline gather over **our own
 * exile** whose picks go onto our library's top. It brings spent cards home to be drawn again, so it
 * reads as recursion — as the same move out of our own graveyard (Sequestered Stash) already did. The
 * pipeline regrowth reader used to accept only graveyards and the source's linked pile, leaving the
 * ability with no intent at all.
 */
class ReturnFromOwnExileReadingAiTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }.associateBy { it.name } }

    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("putting cards from our own exile on top of our library is recursion") {
        withClue("Mirror of Fate's own-exile gather moved onto our library's top reads as recursion") {
            CardIntentAnalyzer.analyze(card("Mirror of Fate")).tags shouldContain IntentTag.RECURSION
        }
    }
})
