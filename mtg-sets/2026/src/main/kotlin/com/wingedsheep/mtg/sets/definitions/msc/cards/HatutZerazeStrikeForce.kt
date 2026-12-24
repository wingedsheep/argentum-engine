package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HatutZerazeStrikeForce = card("Hatut Zeraze Strike Force") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Spy Warrior"
    power = 2
    toughness = 2
    oracleText = "When you cast this spell, copy it for each time you've cast your commander from the command zone " +
        "this game.\n" +
        "When this creature enters, destroy up to one target artifact or enchantment."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity, copies = DynamicAmounts.commanderCastCount(), mayChooseNewTargets = false)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment), optional = true)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Toni Infante"
        flavorText = "Wakanda's dogs of war keep it safe from the shadows."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d96a9ecd-86a3-49ae-851c-ce93b0dca6af.jpg?1783903298"
    }
}
