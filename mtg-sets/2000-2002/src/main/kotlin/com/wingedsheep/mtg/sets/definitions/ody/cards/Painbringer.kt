package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Painbringer = card("Painbringer") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Minion"
    power = 1
    toughness = 1
    oracleText = "{T}, Exile any number of cards from your graveyard: Target creature gets -X/-X until end of turn, " +
        "where X is the number of cards exiled this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileXFromGraveyard())
        val t = target(TargetFilter.Creature)
        val negX = -DynamicAmounts.xValue()
        effect = Effects.ModifyStats(negX, negX, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f993815-af2f-4fa0-8848-979fc8c72d9a.jpg?1783945241"
    }
}
