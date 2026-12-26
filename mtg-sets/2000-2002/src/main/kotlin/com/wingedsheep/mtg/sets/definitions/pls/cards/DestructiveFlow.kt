package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DestructiveFlow = card("Destructive Flow") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player sacrifices a nonbasic land of their choice."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Sacrifice(GameObjectFilter.Land.nonbasic(), target = EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Don Hazeltine"
        flavorText = "Stage two of the Phyrexian invasion included the complete alteration of Dominaria's landscape."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7db86e34-c3ec-4a29-8779-81350a985644.jpg?1783945608"
    }
}
