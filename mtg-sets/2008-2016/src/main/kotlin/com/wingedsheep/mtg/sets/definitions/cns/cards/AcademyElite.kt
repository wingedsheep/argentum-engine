package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AcademyElite = card("Academy Elite") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it, where X is the number of instant and sorcery " +
        "cards in all graveyards.\n" +
        "{2}{U}, Remove a +1/+1 counter from this creature: Draw a card, then discard a card."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.InstantOrSorcery)))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.DrawCards(1) then Effects.Discard(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ade36a19-61da-4ed5-9ceb-8dbc6038b4bb.jpg?1783939377"
    }
}
