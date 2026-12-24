package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Ingenuity Engine
 * {7}
 * Artifact
 * Cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)
 * {1}, {T}, Sacrifice an artifact: Return target artifact you control to its owner's hand.
 */
val IngenuityEngine = card("Ingenuity Engine") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)\n{1}, {T}, Sacrifice an artifact: Return target artifact you control to its owner's hand."
    keywords(Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        val t = target(TargetFilter.Artifact.youControl())
        effect = Effects.Move(t, Zone.HAND)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "317"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac255db4-9c46-4971-bf89-f9014602999c.jpg"
    }
}
