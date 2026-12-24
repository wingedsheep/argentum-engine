package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity

val BroodmateTyrant = card("Broodmate Tyrant") {
    manaCost = "{4}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, create a 5/5 red Dragon creature token with flying.\n" +
        "Encore {5}{B}{R}{G}"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = 1,
            creatureTypes = setOf("Dragon"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/5/7/57b8e825-eef6-4d37-892a-6e28597679ee.jpg?1783911125"
        )
    }

    encore("{5}{B}{R}{G}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Chris Rahn"
        flavorText = "Karrthus was not the first Tyrant of Jund, nor will he be the last."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b46d498b-dac3-4ab0-bcd6-514025a046aa.jpg?1783911418"
        ruling("2024-06-07", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2024-06-07", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
        ruling("2024-06-07", "Each token must attack the appropriate player if able.")
        ruling("2024-06-07", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2024-06-07", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2024-06-07", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2024-06-07", "Encore is an activated ability that functions from the graveyard. \"Encore [cost]\" means \"[Cost], Exile this card from your graveyard: For each opponent, create a token that's a copy of this card that attacks that opponent this turn if able. The tokens gain haste. Sacrifice them at the beginning of the next end step. Activate only as a sorcery.\"")
        ruling("2024-06-07", "Exiling the card with encore is a cost to activate the encore ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
    }
}
