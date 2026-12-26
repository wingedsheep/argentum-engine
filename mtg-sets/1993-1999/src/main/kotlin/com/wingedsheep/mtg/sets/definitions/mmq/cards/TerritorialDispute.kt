package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TerritorialDispute = card("Territorial Dispute") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you sacrifice a land.\n" +
        "Players can't play lands."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Sacrifice(GameObjectFilter.Land), Effects.SacrificeTarget(EffectTarget.Self))
    }

    staticAbility {
        ability = PlayersCantPlayLands()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Mike Ploog"
        flavorText = "Bit by bit, Mercadia City had forced the Cho-Arrim from their ancestral lands. They would be pushed no further."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fa8a13a-f09f-4b10-8fab-3ea4fdc643d1.jpg?1783945933"
        ruling("2004-10-04", "Does not stop lands from being put onto the battlefield by a spell or ability. It only stops players from taking the action of playing a land.")
    }
}
