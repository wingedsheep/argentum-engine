package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WrathOfMaritLage = card("Wrath of Marit Lage") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, tap all red creatures.\n" +
        "Red creatures don't untap during their controllers' untap steps."

    val redCreatures = GroupFilter(GameObjectFilter.Creature.withColor(Color.RED))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(redCreatures, Effects.Tap(EffectTarget.IterationEntity))
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, redCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Mike Raabe"
        flavorText = "Dread Marit Lage lies dreaming, not dead."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d512f5c-0327-4d49-8a26-672574a49102.jpg?1783947507"
    }
}
