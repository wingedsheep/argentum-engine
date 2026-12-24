package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val BiomanticMastery = card("Biomantic Mastery") {
    manaCost = "{4}{G/U}{G/U}{G/U}"
    colorIdentity = "UG"
    typeLine = "Sorcery"
    oracleText = "Draw a card for each creature target player controls, then draw a card for each creature another " +
        "target player controls."

    spell {
        val (first, second) = targets(TargetPlayer(count = 2))
        effect = Effects.DrawCards(DynamicAmounts.count(first.asPlayer, Zone.BATTLEFIELD, GameObjectFilter.Creature)) then
            Effects.DrawCards(DynamicAmounts.count(second.asPlayer, Zone.BATTLEFIELD, GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Dan Murayama Scott"
        flavorText = "\"Look beyond, to the vascular awareness that all life is a map to greater knowledge.\"\n—Momir Vig, *Biomancy*, vol. I"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2feb398e-069a-4c30-884c-67292a56ca45.jpg?1783943389"
        ruling("2006-05-01", "You choose both targets before you draw any cards. The targets must be different. One of them may be you.")
    }
}
