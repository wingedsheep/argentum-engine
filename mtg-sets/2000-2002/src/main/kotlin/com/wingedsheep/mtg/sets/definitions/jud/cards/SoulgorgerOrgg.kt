package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulgorgerOrgg = card("Soulgorger Orgg") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Nightmare Orgg"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, you lose all but 1 life.\n" +
        "When this creature leaves the battlefield, you gain life equal to the life you lost when it entered."

    keywords(Keyword.TRAMPLE)

    val noted = DynamicAmounts.castChoice(ChoiceSlot.NOTED_NUMBER)
    triggeredAbility {
        trigger = Triggers.self.enters()
        val amount = DynamicAmounts.max(DynamicAmounts.fixed(0), DynamicAmounts.lifeTotal(Player.You) - 1)
        // Record actual loss after replacements. A copied trigger adds to the same linked amount.
        effect = Effects.LoseLife(amount, EffectTarget.Controller, storeLostAs = "lost") then
            Effects.NoteNumberForSource(noted + DynamicAmounts.storedNumber("lost"))
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.GainLife(noted)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aef55b8-5813-4aff-a35d-4b3cbd4a9ffb.jpg"
    }
}
