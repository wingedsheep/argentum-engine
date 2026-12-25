package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OpalTitan = card("Opal Titan") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a creature spell, if this permanent is an enchantment, it becomes a 4/4 " +
        "Giant creature with protection from each of that spell's colors."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 4, toughness = 4,
            creatureTypes = setOf("Giant"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        ) then Effects.ForEachColorOf(
            EffectTarget.TriggeringEntity,
            Effects.GrantProtectionFromChosenColor(EffectTarget.Self, Duration.Permanent)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/379f1f01-88c6-4cc2-9049-078aa6980582.jpg?1783946373"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2008-04-01", "A \"creature spell\" is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2004-10-04", "If the spell was colorless (an artifact), this card does not get any form of Protection.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
