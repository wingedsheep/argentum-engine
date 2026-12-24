package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val RavenousGigantotherium = card("Ravenous Gigantotherium") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "Devour 3 (As this creature enters, you may sacrifice any number of creatures. It enters with " +
        "three times that many +1/+1 counters on it.)\n" +
        "When this creature enters, it deals X damage divided as you choose among up to X target " +
        "creatures, where X is its power. Each of those creatures deals damage equal to its power to this " +
        "creature."

    keywords(Keyword.DEVOUR)

    keywordAbility(KeywordAbility.devour(3))

    replacementEffect(EntersWithDevour(multiplier = 3))

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.sourcePower())
        effect = Effects.DividedDamage(
            dynamicTotal = DynamicAmounts.sourcePower(),
            minTargets = 0,
            maxTargets = Int.MAX_VALUE,
        ) then Effects.ForEachTarget(
            Effects.DealDamage(
                amount = DynamicAmounts.propertyOf(EffectTarget.ContextTarget(0), EntityNumericProperty.Power),
                target = EffectTarget.Self,
                damageSource = EffectTarget.ContextTarget(0),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Bartłomiej Gaweł"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca260253-40b8-4846-9e41-4e9cfc56d691.jpg?1783931210"
        ruling("2020-04-17", "The creatures targeted by Ravenous Gigantotherium's ability deal damage back to Ravenous Gigantotherium before dying if they're dealt lethal damage.")
        ruling("2020-04-17", "Ravenous Gigantotherium can't devour creatures entering the battlefield at the same time as it.")
        ruling("2020-04-17", "You divide the damage as Ravenous Gigantotherium's triggered ability is put onto the stack, not as it resolves. Each target must be assigned at least 1 damage. You can't choose more than X targets and assign 0 damage to a target.")
        ruling("2020-04-17", "The value of X is locked in as you divide the damage while putting Ravenous Gigantotherium's ability onto the stack. Changing Ravenous Gigantotherium's power after that time won't change how much damage is dealt.")
        ruling("2020-04-17", "Static abilities, such as that of Glorious Anthem, modify Ravenous Gigantotherium's power before its triggered ability is put onto the stack. Spells, activated abilities, and triggered abilities can't raise its power in time to change the value of X.")
        ruling("2020-04-17", "You may choose zero targets. If you do, Ravenous Gigantotherium deals no damage and is dealt no damage.")
        ruling("2020-04-17", "If some of the targets become illegal for Ravenous Gigantotherium's ability, the original division of damage still applies, but the damage that would have been dealt to illegal targets isn't dealt at all.")
    }
}
