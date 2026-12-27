package com.wingedsheep.sdk.serialization

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyCounterPlacement
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.ReselectTargetRandomlyEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.FlipCoinsEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

/** New optional fields stay absent from older cards even when a snapshot writer encodes defaults. */
private inline fun <reified T> checkOption(original: T, configured: T, vararg fields: String) {
    val json = Json(CardSerialization.json) { encodeDefaults = true }
    val legacy = json.encodeToString(original)
    val current = json.encodeToString(configured)
    val oldKeys = json.parseToJsonElement(legacy).jsonObject.keys
    val newKeys = json.parseToJsonElement(current).jsonObject.keys
    for (field in fields) {
        (field in oldKeys) shouldBe false
        (field in newKeys) shouldBe true
    }
    json.decodeFromString<T>(legacy) shouldBe original
    json.decodeFromString<T>(current) shouldBe configured
}

class EffectOptionSerializationTest : FunSpec({
    test("a card name chosen once, and a card copied by name") {
        val choose = ChooseOptionEffect(OptionType.CARD_NAME)
        checkOption<Effect>(choose, choose.copy(unusedCardNames = listOf("First", "Second")), "unusedCardNames")
        val copy = CopyCardIntoCollectionEffect(storeAs = "copy")
        checkOption<Effect>(copy, copy.copy(namedBy = "chosenOption"), "namedBy")
    }

    test("a spell copy can be stored for a later step") {
        val copy = CopyTargetSpellEffect(mayChooseNewTargets = false)
        checkOption<Effect>(copy, copy.copy(storeCopiesAs = "copies"), "storeCopiesAs")
    }

    test("a random reselection can cover every target and exclude a player") {
        val reselect = ReselectTargetRandomlyEffect()
        checkOption<Effect>(reselect, reselect.copy(everyTarget = true, excluding = Player.You), "everyTarget", "excluding")
    }

    test("a variable number of flips with a winner") {
        val flip = FlipCoinsEffect(1)
        checkOption<Effect>(flip, flip.copy(hasWinner = true, dynamicCount = DynamicAmount.XValue), "hasWinner", "dynamicCount")
    }

    test("a keyword identifies both the counter instruction and its matching replacement") {
        val put = AddDynamicCountersEffect(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmount.Fixed(1), EffectTarget.Self)
        checkOption<Effect>(put, put.copy(fromKeyword = Keyword.MODULAR), "fromKeyword")
        val replacement = ModifyCounterPlacement()
        checkOption<ReplacementEffect>(replacement, replacement.copy(fromKeyword = Keyword.MODULAR), "fromKeyword")
    }

    test("a choice conditional on how the entering permanent was cast") {
        val choice = EntersWithChoice(ChoiceType.COLOR)
        checkOption<ReplacementEffect>(choice, choice.copy(condition = Conditions.Escaped), "condition")
    }

    test("permission that opens only on the turn it expires") {
        checkOption<MayPlayExpiry>(MayPlayExpiry.UntilEndOfNextTurn, MayPlayExpiry.DuringYourNextTurn, "onlyOnClosingTurn")
    }

    test("protection from permanents with a specified counter") {
        val protection = KeywordAbility.Protection(ProtectionScope.WithCounter(CounterType.CORRUPTION))
        val json = CardSerialization.json
        val serialized = json.encodeToString<KeywordAbility>(protection)
        json.decodeFromString<KeywordAbility>(serialized) shouldBe protection
    }
})
