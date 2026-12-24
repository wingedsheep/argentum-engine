package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val HarvestWurm = card("Harvest Wurm") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, sacrifice it unless you return a basic land card from your graveyard " +
        "to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val lands = gather(Zone.GRAVEYARD, filter = GameObjectFilter.BasicLand)
            val returned = chooseUpTo(1, lands, prompt = "Return a basic land card to your hand or sacrifice Harvest Wurm")
            toHand(returned)
            ifNotEmpty(returned) {
                run(Effects.Nothing)
            } orElse {
                run(SacrificeSelfEffect)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Stephen L. Walsh"
        flavorText = "The wurm's weave\n—Elvish expression meaning \"plowed fields\""
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d21139d-edfc-4140-aa43-d4165331d7f3.jpg?1783946719"
        ruling("2008-04-01", "When the ability resolves, you choose whether to sacrifice the creature or perform the other action. If you can’t perform the other action, then you must sacrifice the creature.")
        ruling("2008-04-01", "If the creature is no longer on the battlefield when the ability resolves, you may still perform the action if you want.")
    }
}
