package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrosanReclamation = card("Krosan Reclamation") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target player shuffles up to two target cards from their graveyard into their library.\n" +
        "Flashback {1}{G} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val player = target(Targets.Player)
        val cards = targets(
            TargetFilter(GameObjectFilter.Any.ownedByTargetPlayer(), zone = Zone.GRAVEYARD),
            count = 2,
            optional = true,
        )
        // The chosen player shuffles once, even if no cards were chosen.
        effect = Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.LIBRARY)) then
            Effects.ShuffleLibrary(player)
    }

    keywordAbility(KeywordAbility.flashback("{1}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b3c5144-7e15-46c6-b819-d729ecb30bb1.jpg"
    }
}
