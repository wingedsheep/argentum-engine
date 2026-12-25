package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KineticOoze = card("Kinetic Ooze") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "When this creature enters, destroy up to one target artifact or enchantment with mana value X or " +
        "less. If X is 5 or more, you draw a card. If X is 10 or more, double the number of +1/+1 counters " +
        "on any number of other target creatures."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val artifact = target(
            TargetFilter(GameObjectFilter.ArtifactOrEnchantment.manaValueAtMostDynamic(DynamicAmounts.castX())),
            optional = true
        )
        val tenOrMore = Conditions.CompareAmounts(DynamicAmounts.castX(), ComparisonOperator.GTE, 10)
        val creatures = targets(
            TargetFilter.Creature.other(), optional = true,
            dynamicMaxCount = DynamicAmounts.conditional(tenOrMore, DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).count(), DynamicAmounts.fixed(0))
        )
        effect = Effects.Destroy(artifact) then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.castX(), ComparisonOperator.GTE, 5), Effects.DrawCards(1)) then
            Effects.ForEachTargetOf(creatures, Effects.DoubleCounters(target = EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Raph Lomotan"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f18ee3a2-997e-47e6-96b9-7438307f4bc5.jpg?1783903853"
        ruling("2026-03-20", "If a permanent has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
