package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HiddenHerd = card("Hidden Herd") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When an opponent plays a nonbasic land, if this permanent is an enchantment, it becomes a 3/3 " +
        "Beast creature."

    triggeredAbility {
        trigger = Triggers.anOpponent.playsLand()
        interveningIf = Conditions.All(
            Conditions.SourceMatches(GameObjectFilter.Enchantment),
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Land.nonbasic())
        )
        effect = Effects.BecomeCreature(
            power = 3, toughness = 3,
            creatureTypes = setOf("Beast"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "262"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20f07992-1f81-440a-a80a-164c44d0a471.jpg?1783946314"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "Does not trigger on lands put onto the battlefield by a spell or ability.")
    }
}
