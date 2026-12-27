package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PilloryOfTheSleepless = card("Pillory of the Sleepless") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block.\n" +
        "Enchanted creature has \"At the beginning of your upkeep, you lose 1 life.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.LoseLife(1, EffectTarget.Controller)
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Mark Romanoski"
        flavorText = "Which is worse—the sleep which never ends or that which never comes?"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36964bbd-f068-4a69-8d6b-7e4e97938b98.jpg"
        ruling("2018-03-16", "The controller of the enchanted creature will lose 1 life, not the controller of Pillory of the Sleepless.")
    }
}
