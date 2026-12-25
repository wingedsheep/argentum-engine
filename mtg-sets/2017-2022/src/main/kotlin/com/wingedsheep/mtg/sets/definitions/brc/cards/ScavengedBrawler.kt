package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScavengedBrawler = card("Scavenged Brawler") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 4
    toughness = 4
    oracleText = "Flying, vigilance, trample, lifelink\n" +
        "{5}, Exile this card from your graveyard: Choose target creature. Put four +1/+1 counters, a " +
        "flying counter, a vigilance counter, a trample counter, and a lifelink counter on that creature. " +
        "Activate only as a sorcery."

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.TRAMPLE, Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.ExileSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, t) then
            Effects.AddCounters(CounterType.FLYING, 1, t) then
            Effects.AddCounters(CounterType.VIGILANCE, 1, t) then
            Effects.AddCounters(CounterType.TRAMPLE, 1, t) then
            Effects.AddCounters(CounterType.LIFELINK, 1, t)
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Craig J Spearing"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afd0ba67-cbb7-49fe-83a0-02e85a37d9d6.jpg?1783919718"
    }
}
