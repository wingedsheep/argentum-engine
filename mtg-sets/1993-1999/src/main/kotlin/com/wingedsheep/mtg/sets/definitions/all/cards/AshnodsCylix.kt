package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player

val AshnodsCylix = card("Ashnod's Cylix") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target player looks at the top three cards of their library, puts one of them back on " +
        "top of their library, then exiles the rest."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(3, player.asPlayer), lookAudience = LookAudience.None)
            val (_, rest) = chooseExactlySplit(
                1, cards, chooser = Chooser.TargetPlayer, alwaysPrompt = true,
                prompt = "Choose a card to leave on top of your library. Exile the rest."
            )
            exile(rest, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Nicola Leonard"
        flavorText = "Few remember that Ashnod's defilement of Terisiare's resources outstripped even that of her peers."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d84e6fcf-4745-4dfb-9103-17beec4e45b6.jpg?1783947163"
        ruling("2004-10-04", "If the player has less than 3 cards in their library, look at as many as they have, put one back, and exile the others.")
    }
}
