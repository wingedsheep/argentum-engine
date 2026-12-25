package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity

val PhyrexianTriniform = card("Phyrexian Triniform") {
    manaCost = "{9}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Golem"
    power = 9
    toughness = 9
    oracleText = "When this creature dies, create three 3/3 colorless Phyrexian Golem artifact creature tokens.\n" +
        "Encore {12} ({12}, Exile this card from your graveyard: For each opponent, create a token copy " +
        "that attacks that opponent this turn if able. They gain haste. Sacrifice them at the beginning of " +
        "the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 3, toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true, count = 3,
            imageUri = "https://cards.scryfall.io/normal/front/4/6/46161339-7173-4265-9691-106be5536b2d.jpg?1783909748"
        )
    }

    encore("{12}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "331"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af2a6582-2281-4f75-8103-80fcb2846805.jpg?1783928749"
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
