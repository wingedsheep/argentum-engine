package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val RottingGiant = card("Rotting Giant") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Giant"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks or blocks, sacrifice it unless you exile a card from your graveyard."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.PayOrSuffer(Costs.pay.Exile(zone = Zone.GRAVEYARD), SacrificeSelfEffect)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Kev Walker"
        flavorText = "Wracked with rot, it wrecks and ruins."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a2db4b2-6209-4a49-b868-e5d229ffcbc1.jpg?1783945239"
    }
}
