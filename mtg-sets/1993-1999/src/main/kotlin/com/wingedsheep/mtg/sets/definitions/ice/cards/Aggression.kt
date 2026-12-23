package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Aggression = card("Aggression") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant non-Wall creature\n" +
        "Enchanted creature has first strike and trample.\n" +
        "At the beginning of the end step of enchanted creature's controller, destroy that creature if it " +
        "didn't attack this turn."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.notSubtype(Subtype.WALL)))

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE)
    }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.END)
        effect = Effects.If(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Permanent.didntAttackThisTurn()),
            Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "169"
        artist = "Rick Emond"
        flavorText = "The star that burns twice as bright burns half as long."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3f26060-0c24-496c-b8e2-4dac7ea6166b.jpg?1783947493"
        ruling("2006-10-15", "Moving the enchantment after the ability triggers will not affect which creatures are affected.")
    }
}
