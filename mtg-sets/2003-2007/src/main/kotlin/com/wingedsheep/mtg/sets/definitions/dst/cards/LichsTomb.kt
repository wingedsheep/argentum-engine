package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LichsTomb = card("Lich's Tomb") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "You don't lose the game for having 0 or less life.\n" +
        "Whenever you lose life, sacrifice a permanent for each 1 life you lost. (Damage causes loss of " +
        "life.)"

    staticAbility {
        ability = GrantCantLoseGameFromLife
    }

    triggeredAbility {
        trigger = Triggers.you.losesLife()
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent, DynamicAmounts.triggerLifeLost(), EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca24a105-e32a-4b2c-99bf-cfd85bae6229.jpg?1783944422"
    }
}
