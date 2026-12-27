package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AuroraGriffin = card("Aurora Griffin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{W}: Target permanent becomes white until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{W}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChangeColor(permanent, setOf(Color.WHITE))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Ciruelo"
        flavorText = "Though a fierce fighter, its true value is that it inspires beleaguered forces."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfd6c695-1944-4bb0-a701-0daf47cdbcb4.jpg?1783945631"
    }
}
