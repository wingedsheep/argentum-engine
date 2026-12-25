package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OpalAcrolith = card("Opal Acrolith") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a creature spell, if this permanent is an enchantment, it becomes a " +
        "2/4 Soldier creature.\n" +
        "{0}: This permanent becomes an enchantment."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 2, toughness = 4,
            creatureTypes = setOf("Soldier"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.GrantStaticAbility(
            RemoveCardType("CREATURE"), EffectTarget.Self, Duration.Permanent, gainsAbility = false
        ) then Effects.AddCardType("ENCHANTMENT", EffectTarget.Self) then
            Effects.LoseAllCreatureTypes(EffectTarget.Self, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Robh Ruppel"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/839b4c10-f68f-4321-82ee-5ec257f63866.jpg?1783946373"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2008-04-01", "A \"creature spell\" is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2004-10-04", "When it turns into an enchantment, it is no longer a creature.")
        ruling("2004-10-04", "Changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
