package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfMaritLage = card("Curse of Marit Lage") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, tap all Islands.\n" +
        "Islands don't untap during their controllers' untap steps."

    val islands = GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(islands, Effects.Tap(EffectTarget.IterationEntity))
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, islands)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "181"
        artist = "Amy Weber"
        flavorText = "\"Our world has not felt her thundering steps in lifetimes, but Marit Lage's presence is still with us.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69b381c1-aa71-4d40-a320-70f58a440d51.jpg?1783947491"
    }
}
