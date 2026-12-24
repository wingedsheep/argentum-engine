package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val EndlessEvil = card("Endless Evil") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "At the beginning of your upkeep, create a token that's a copy of enchanted creature, except the " +
        "token is 1/1.\n" +
        "When enchanted creature dies, if that creature was a Horror, return this card to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EnchantedCreature, overridePower = 1, overrideToughness = 1)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        interveningIf = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Creature.withSubtype("Horror"))
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "615"
        artist = "Diego Gisbert"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/428343cf-54e6-42df-aee3-d85e6874e437.jpg?1783922538"
        ruling("2022-06-10", "If the copied creature is a token, the new token that's created copies the original characteristics of that token, with the exceptions noted above.")
        ruling("2022-06-10", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2022-06-10", "Except for power and toughness, the token copies exactly what was printed on the original creature and nothing else (unless that permanent is copying something else or it is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, and so on.")
        ruling("2022-06-10", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2022-06-10", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied, with the exceptions noted above.")
    }
}
