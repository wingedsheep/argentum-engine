package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NullmageAdvocate = card("Nullmage Advocate") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Druid"
    power = 2
    toughness = 3
    oracleText = "{T}: Return two target cards from an opponent's graveyard to their hand. Destroy target artifact or enchantment."

    activatedAbility {
        cost = Costs.Tap
        val cards = targets(
            TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD),
            count = 2,
            sameOwner = true,
        )
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.ForEachTargetOf(cards, Effects.ReturnToHandFromGraveyard(EffectTarget.IterationEntity)) then
            Effects.Destroy(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c29991d-82f2-479d-95ca-5c88e9f3f219.jpg"
        ruling("2004-10-04", "Both cards must be legal targets in the same opponent’s graveyard when you activate the ability.")
    }
}
