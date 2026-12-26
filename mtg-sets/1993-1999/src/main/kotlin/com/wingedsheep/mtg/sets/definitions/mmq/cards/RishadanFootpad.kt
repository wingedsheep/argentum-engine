package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RishadanFootpad = card("Rishadan Footpad") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, each opponent sacrifices a permanent of their choice unless they pay {2}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            suffer = Effects.Sacrifice(GameObjectFilter.Permanent, target = EffectTarget.Controller)
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Adam Rex"
        flavorText = "\"The best things in life are free. Money, for instance.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/493ee964-1a44-46a1-8606-90e215805483.jpg?1783945962"
    }
}
