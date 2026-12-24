package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val FortunateFew = card("Fortunate Few") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Choose a nonland permanent you don't control, then each other player chooses a nonland permanent " +
        "they don't control that hasn't been chosen this way. Destroy all other nonland permanents."

    spell {
        effect = Effects.Pipeline {
            val kept = forEachPlayerAccumulating(Player.EachStartingWithYou) { alreadyChosen ->
                val available = exclude(gather(GameObjectFilter.NonlandPermanent.youDontControl()), alreadyChosen)
                chooseExactly(
                    1, available, useTargetingUI = true,
                    prompt = "Choose a nonland permanent you don't control to keep",
                )
            }
            destroy(exclude(gather(GameObjectFilter.NonlandPermanent), kept))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Jesper Ejsing"
        flavorText = "\"... Is it over?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d84361bb-abc3-4b2d-9475-700fd262703b.jpg?1783935951"
        ruling("2017-08-25", "After you choose a nonland permanent, each other player does so in turn order starting from the player whose turn it is. Each player will know the choice made by previous players.")
        ruling("2017-08-25", "A permanent with indestructible can be chosen this way even though it wouldn’t be destroyed otherwise.")
        ruling("2017-08-25", "Once Fortunate Few begins resolving, no player may take any actions other than those specified by Fortunate Few until it’s done resolving. Notably, players must act to protect their permanents (such as by activating Kindred Boon) before knowing which permanents will be chosen.")
        ruling("2017-08-25", "Lands can’t be chosen and won’t be destroyed, even if they have other types (such as an artifact land).")
    }
}
