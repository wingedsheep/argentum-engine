package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * An Aura granting its host a bite — Predatory Urge's "{T}: This creature deals damage equal to its
 * power to target creature. That creature deals damage equal to its power to this creature." — is
 * repeatable removal. The bitten creature's blow back at the holder is the bite's own price, as a
 * fight's return damage is. Unread, that blow made the grant's polarity unknown, and the card read
 * "abilities not recognised".
 */
class GrantedBiteAuraReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("the granted bite serves the creature's controller") {
            val grant = card("Predatory Urge").script.staticAbilities.filterIsInstance<GrantActivatedAbility>().single()
            TargetPolarityAnalyzer.grantedActivatedPolarity(grant.ability) shouldBe TargetPolarity.BENEFICIAL
        }

        test("Predatory Urge reads as removal, not as unrecognised") {
            val intent = CardIntentAnalyzer.analyze(card("Predatory Urge"))
            intent.tags shouldContain IntentTag.REMOVAL
        }
    }
}
