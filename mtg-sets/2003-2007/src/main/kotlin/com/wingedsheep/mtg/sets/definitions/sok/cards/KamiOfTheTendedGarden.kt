package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val KamiOfTheTendedGarden = card("Kami of the Tended Garden") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you pay {G}.\n" +
        "Soulshift 3 (When this creature dies, you may return target Spirit card with mana value 3 or less from your graveyard to your hand.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Mana("{G}"), SacrificeSelfEffect)
    }

    soulshift(3)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdedd830-9200-4e8b-84b4-00dc58cace35.jpg?1783944138"
    }
}
