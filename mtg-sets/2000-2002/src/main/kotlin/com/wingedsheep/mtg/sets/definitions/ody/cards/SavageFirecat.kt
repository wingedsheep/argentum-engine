package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SavageFirecat = card("Savage Firecat") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Cat"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "This creature enters with seven +1/+1 counters on it.\n" +
        "Whenever you tap a land for mana, remove a +1/+1 counter from this creature."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 7, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.tapsLandForMana()
        effect = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52e14dbe-4d33-405c-ab84-2fc6b1e000b8.jpg?1783945224"
    }
}
