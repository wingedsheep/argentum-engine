package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DodgyJalopy = card("Dodgy Jalopy") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Artifact — Vehicle"
    toughness = 5
    oracleText = "Trample\n" +
        "Dodgy Jalopy's power is equal to the greatest mana value among creatures you control.\n" +
        "Crew 3\n" +
        "Scavenge {2}{G} ({2}{G}, Exile this card from your graveyard: Put a number of +1/+1 counters " +
        "equal to this card's power on target creature. Scavenge only as a sorcery.)"

    dynamicPower(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxManaValue())

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.crew(3))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.ExileSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sourcePower(), t)
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Sean Murray"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b5617c2-6d23-4bfb-bc1f-c27f0cfdb022.jpg?1783923358"
        ruling("2022-04-29", "Exiling the card with scavenge is part of the cost of activating the scavenge ability. Once the ability is activated and the cost is paid, it's too late to stop the ability from being activated by trying to remove the card from the graveyard.")
        ruling("2022-04-29", "The ability that defines Dodgy Jalopy's power works in all zones, not just on the battlefield.")
        ruling("2022-04-29", "The number of counters given by Dodgy Jalopy's scavenge ability is its power as it last existed in your graveyard before exiling it. Players can't change how many counters it gives out after you've activated the ability by destroying the creature you control with the highest mana value.")
    }
}
