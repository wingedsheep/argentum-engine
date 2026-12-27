package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CatharticOperation = card("Cathartic Operation") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Instant"
    oracleText = "Return up to two target creature cards from your graveyard to your hand, then seek two noncreature, nonland cards."

    spell {
        val group = targets(TargetFilter.CreatureInYourGraveyard, count = 2, optional = true)
        effect = Effects.ForEachTargetOf(group,
            Effects.ReturnToHandFromGraveyard(EffectTarget.IterationEntity)
        ) then Patterns.Library.seek(GameObjectFilter.Nonland.notCreature(), count = 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Julia Metzger"
        flavorText = "It was a quiet moment, and a heavy one. It was full of all they had lost, and the hope they had despite it all."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0db1be5-db64-4577-8429-e96df0db69b0.jpg?1793878137"
    }
}
