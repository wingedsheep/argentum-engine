package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Onslaught = card("Onslaught") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a creature spell, tap target creature."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Paolo Parente"
        flavorText = "The last thing to go through the mogg's mind was its teeth."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0afaf142-dbca-45bf-aea2-01c53bda635a.jpg?1783946510"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2004-10-04", "Can target an already tapped creature.")
        ruling("2004-10-04", "The ability is not optional. If you have the only targetable creatures, you have to tap one of your own.")
    }
}
