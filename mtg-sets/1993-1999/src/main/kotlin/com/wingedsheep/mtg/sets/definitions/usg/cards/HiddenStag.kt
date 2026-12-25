package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HiddenStag = card("Hidden Stag") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent plays a land, if this permanent is an enchantment, it becomes a 3/2 Elk " +
        "Beast creature.\n" +
        "Whenever you play a land, if this permanent is a creature, it becomes an enchantment."

    triggeredAbility {
        trigger = Triggers.anOpponent.playsLand()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 3, toughness = 2,
            creatureTypes = setOf("Elk", "Beast"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    triggeredAbility {
        trigger = Triggers.you.playsLand()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Creature)
        effect = Effects.GrantStaticAbility(
            RemoveCardType("CREATURE"), EffectTarget.Self, Duration.Permanent, gainsAbility = false
        ) then Effects.AddCardType("ENCHANTMENT", EffectTarget.Self) then
            Effects.LoseAllCreatureTypes(EffectTarget.Self, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "265"
        artist = "Berry"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/0501e115-ef61-4db5-bdb3-36dc4334431c.jpg?1783946312"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "Does not trigger on lands put onto the battlefield by a spell or ability.")
    }
}
