package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.freerunning
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val PettyLarceny = card("Petty Larceny") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Freerunning {1}{B} (You may cast this spell for its freerunning cost if you dealt combat damage to a player this turn with an Assassin or commander.)\n" +
        "Look at the top two cards of target opponent's library and exile those cards face down. You may play those cards for as long as they remain exiled, and mana of any type can be spent to cast them. Create a Treasure token."

    freerunning("{1}{B}")

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(2, Player.TargetOpponent))
            move(top, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN, lookableInExile = true)
            run(Effects.GrantMayPlayFromExile(top, expiry = MayPlayExpiry.Permanent, withAnyManaType = true))
            run(Effects.CreateTreasure(1))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45abc0a4-ae33-470f-9a39-2dd776dd6adb.jpg?1783910980"
        ruling("2024-07-05", "Once an Assassin creature or commander you control deals combat damage to a player in a turn, you can cast spells for their freerunning costs for the rest of that turn. It doesn’t matter what happens to that Assassin or commander after that.")
        ruling("2024-07-05", "If you leave the game, the cards remain exiled face down indefinitely. No player may look at them.")
        ruling("2024-07-05", "You pay all costs and follow all normal timing rules for cards played this way. For example, if one of the exiled cards is a land card, you may play it only during your main phase while the stack is empty.")
    }
}
