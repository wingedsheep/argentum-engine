package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Overtaker = card("Overtaker") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{3}{U}, {T}, Discard a card: Untap target creature and gain control of it until end of turn. That " +
        "creature gains haste until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.Untap(t) then
            Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Clyde Caldwell"
        flavorText = "\"It's no challenge to master a Mercadian.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/4/145903cb-9eaa-4f3c-a376-88dcd474ffda.jpg?1783945964"
    }
}
