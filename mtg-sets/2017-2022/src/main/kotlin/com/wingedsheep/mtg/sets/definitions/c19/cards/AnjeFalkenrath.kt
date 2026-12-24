package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AnjeFalkenrath = card("Anje Falkenrath") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Vampire"
    power = 1
    toughness = 3
    oracleText = "Haste\n" +
        "{T}, Discard a card: Draw a card.\n" +
        "Whenever you discard a card, if it has madness, untap Anje Falkenrath."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Discard())
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.discards()
        interveningIf = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.withKeyword(Keyword.MADNESS))
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "37"
        artist = "Cynthia Sheppard"
        flavorText = "\"We all hide a little madness behind our sophistication, do we not?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/913dd06f-ed2f-4128-9c9d-9cd0d8a55425.jpg?1783932801"
        ruling("2019-08-23", "If you discard a card with madness to pay the cost of Anje’s activated ability, you’ll draw a card last. You may untap Anje before or after you choose whether to cast the discarded card, but not after you’ve chosen to cast it but before that spell resolves.")
    }
}
