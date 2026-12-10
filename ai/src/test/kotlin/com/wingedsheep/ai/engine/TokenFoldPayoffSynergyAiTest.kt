package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.shm.cards.RhysTheRedeemed
import com.wingedsheep.mtg.sets.definitions.soi.cards.SecondHarvest
import com.wingedsheep.mtg.sets.definitions.tmp.cards.Overrun
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "For each creature token you control, create a token that's a copy of that creature" (Rhys the
 * Redeemed, Second Harvest) pays off once per token the deck has made, so it rewards the tokens axis
 * the token makers feed. A fold over every creature you control (Overrun) is a mass pump, not a
 * token payoff.
 */
class TokenFoldPayoffSynergyAiTest : FunSpec({

    test("a fold over your creature tokens rewards token makers") {
        listOf(RhysTheRedeemed, SecondHarvest).forEach { card ->
            withClue(card.name) {
                SynergyAxes.of(card).rewards shouldContain SynergyAxis.TOKENS
            }
        }
    }

    test("a fold over every creature you control does not read as a token payoff") {
        SynergyAxes.of(Overrun).rewards shouldNotContain SynergyAxis.TOKENS
    }
})
