package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LaraCroftTombRaider = card("Lara Croft, Tomb Raider") {
    manaCost = "{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Ranger"
    power = 3
    toughness = 4
    oracleText = "First strike, reach\n" +
        "Whenever Lara Croft attacks, exile up to one target legendary artifact card or legendary land card from a graveyard and put a discovery counter on it. You may play a card from exile with a discovery counter on it this turn.\n" +
        "Raid — At end of combat on your turn, if you attacked this turn, create a Treasure token."

    keywords(Keyword.FIRST_STRIKE, Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val relic = target(TargetFilter(GameObjectFilter.ArtifactOrLand.legendary(), zone = Zone.GRAVEYARD), optional = true)
        // Declining the target still opens this turn's play. A discovered card can belong to anyone.
        effect = Effects.Exile(relic, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.DISCOVERY) then
            Effects.GrantMayPlayFromExile(
                includeMatchingExiledCards = GameObjectFilter.Any.withCounter(CounterType.DISCOVERY),
                maxPlays = 1
            )
        description = "Whenever Lara Croft attacks, exile up to one target legendary artifact card or legendary land card from a graveyard and put a discovery counter on it. You may play a card from exile with a discovery counter on it this turn."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END_COMBAT)
        interveningIf = Conditions.YouAttackedThisTurn
        effect = Effects.CreateTreasure()
        description = "Raid — At end of combat on your turn, if you attacked this turn, create a Treasure token."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1501"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/098c976b-6096-4ac7-8d52-2f219ae21d1f.jpg?1783913475"
    }
}
