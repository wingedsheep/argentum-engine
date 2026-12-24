package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val EldritchPact = card("Eldritch Pact") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player draws X cards and loses X life, where X is the number of cards in their graveyard."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val x = storeNumber(DynamicAmounts.zone(Player.TargetPlayer, Zone.GRAVEYARD, GameObjectFilter.Any).count())
            run(Effects.DrawCards(x.amount, t))
            run(Effects.LoseLife(x.amount, t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Peter Polach"
        flavorText = "The Night Serpent tasted the warlock's ambition and savored the dark hunger in her soul."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d578bdc3-1edf-4267-b612-2236b54329c6.jpg?1783922764"
    }
}
