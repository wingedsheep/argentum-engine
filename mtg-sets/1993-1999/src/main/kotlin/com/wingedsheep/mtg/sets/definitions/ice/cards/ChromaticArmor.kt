package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChromaticArmor = card("Chromatic Armor") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As this Aura enters, choose a color.\n" +
        "This Aura enters with a sleight counter on it.\n" +
        "Prevent all damage that would be dealt to enchanted creature by sources of the last chosen color.\n" +
        "{X}: Put a sleight counter on this Aura and choose a color. X is the number of sleight counters " +
        "on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    replacementEffect(EntersWithChoice(ChoiceType.COLOR))
    replacementEffect(EntersWithCounters(CounterType.SLEIGHT, 1, selfOnly = true))
    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.EnchantedCreature,
                source = GameObjectFilter.Any.sharingChosenColorWithSource()
            )
        )
    )

    activatedAbility {
        cost = Costs.Mana("{X}")
        xDefinedAs = DynamicAmounts.countersOnSelf(CounterType.SLEIGHT)
        effect = Effects.AddCounters(CounterType.SLEIGHT, 1, EffectTarget.Self) then
            Effects.ChooseColorForTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "283"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2657e85b-8f77-41fa-9df2-233443efef43.jpg?1783947468"
    }
}
