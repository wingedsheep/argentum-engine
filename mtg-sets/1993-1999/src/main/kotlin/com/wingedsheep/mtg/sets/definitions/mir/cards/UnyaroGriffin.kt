package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnyaroGriffin = card("Unyaro Griffin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Sacrifice this creature: Counter target red instant or sorcery spell."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        target(TargetFilter.InstantOrSorcerySpellOnStack.withColor(Color.RED))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Al Davidson"
        flavorText = "The griffin's shadow gives courage to the righteous and dread to the idle."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6db3573-2cc5-47ca-b65f-080aab7fdddc.jpg?1783947117"
    }
}
