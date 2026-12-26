package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HolisticWisdom = card("Holistic Wisdom") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{2}, Exile a card from your hand: Return target card from your graveyard to your hand if it " +
        "shares a card type with the card exiled this way. (Artifact, battle, creature, enchantment, " +
        "kindred, instant, land, planeswalker, and sorcery are card types.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ExileFromHand())
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Any.sharingCardTypeWith(EffectTarget.ExiledAsCost()), t),
            Effects.ReturnToHandFromGraveyard(t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2134a564-b089-4049-bd9c-a3f10e072263.jpg?1783945217"
    }
}
