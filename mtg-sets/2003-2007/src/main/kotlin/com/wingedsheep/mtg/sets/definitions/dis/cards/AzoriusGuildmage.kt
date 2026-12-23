package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AzoriusGuildmage = card("Azorius Guildmage") {
    manaCost = "{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Vedalken Wizard"
    power = 2
    toughness = 2
    oracleText = "{2}{W}: Tap target creature.\n" +
        "{2}{U}: Counter target activated ability. (Mana abilities can't be targeted.)"

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        target(TargetFilter.ActivatedAbilityOnStack)
        effect = Effects.CounterAbility()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81f0f0ce-7c23-444c-9d9f-bfa9c8705fd5.jpg?1783943390"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
