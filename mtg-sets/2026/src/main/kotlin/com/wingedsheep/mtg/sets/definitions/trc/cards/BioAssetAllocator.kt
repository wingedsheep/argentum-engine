package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BioAssetAllocator = card("Bio-Asset Allocator") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Borg"
    power = 3
    toughness = 4
    oracleText = "Artifact creatures you control have \"Whenever this creature attacks, each opponent loses 1 life " +
        "and you gain 1 life.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "196"
        artist = "Björn Barends"
        flavorText = "\"Your life as it has been is over.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb9805a5-eea3-48a8-92b6-7387bb23bc88.jpg?1784036706"
    }
}
