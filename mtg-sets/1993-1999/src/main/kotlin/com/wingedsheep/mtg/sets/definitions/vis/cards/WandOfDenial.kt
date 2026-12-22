package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val WandOfDenial = card("Wand of Denial") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Look at the top card of target player's library. If it's a nonland card, you may pay 2 life. " +
        "If you do, put it into that player's graveyard."

    activatedAbility {
        cost = Costs.Tap
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, player.asPlayer))
            ifNotEmpty(top, GameObjectFilter.Nonland) {
                run(Effects.MayPay(
                    cost = Effects.PayLife(2),
                    then = Effects.Move(top.asTarget, Zone.GRAVEYARD, fromZone = Zone.LIBRARY),
                    descriptionOverride = "Pay 2 life to put this card into its owner's graveyard?",
                    subject = top.asTarget
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Steve Luke"
        flavorText = "You'll never miss what you never had."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b1c856f-6d29-4bfc-976e-7875d60abd52.jpg?1783946972"
    }
}
