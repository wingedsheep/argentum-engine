package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongTargetsEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RhinoTerribleTrampler = card("Rhino, Terrible Trampler") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Villain"
    power = 7
    toughness = 6
    oracleText = "Trample\n" +
        "When Rhino enters, destroy target artifact or land. Distribute three +1/+1 counters among up to " +
        "three other target creatures. They gain trample until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.ArtifactOrLand)
        val creatures = targets(TargetFilter.Creature.other(), count = 3, optional = true)
        effect = Effects.Destroy(permanent) then
            DistributeCountersAmongTargetsEffect(
                totalCounters = DynamicAmounts.fixed(3),
                among = creatures.first().name.substringBefore('[')
            ) then Effects.ForEachTargetOf(creatures, Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "730"
        artist = "Erikas Perl"
        flavorText = "\"Gettin' in and gettin' out ain't a problem. You want the place to stay standing? No promises there.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bce41d3-d59a-4d70-8df3-1cbb3a13be94.jpg?1783903035"
    }
}
