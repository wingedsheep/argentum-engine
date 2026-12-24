package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val HulksThunderclap = card("Hulk's Thunderclap") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, you may behold a Gamma creature. (You may choose a " +
        "Gamma creature you control or reveal a Gamma creature card from your hand.)\n" +
        "Target creature you control deals damage equal to its power to another target creature. If this " +
        "spell's additional cost was paid, destroy target noncreature artifact or noncreature enchantment."

    keywordAbility(KeywordAbility.optionalAdditionalCost(
        Costs.additional.Behold(filter = GameObjectFilter.Creature.withSubtype("Gamma"))
    ))

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)

        val paidSource = kickerTarget(TargetFilter.CreatureYouControl)
        val paidVictim = kickerTarget(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        val objectToDestroy = kickerTarget(TargetFilter((GameObjectFilter.Artifact or GameObjectFilter.Enchantment).notCreature()))
        kickerEffect = Effects.DealDamage(DynamicAmounts.powerOf(paidSource), paidVictim, damageSource = paidSource) then
            Effects.Destroy(objectToDestroy)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "725"
        artist = "Dan Brereton"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddd8d212-dc93-4986-9907-c7d37092f68f.jpg?1783903037"
    }
}
