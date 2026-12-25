package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val EumidianWastewaker = card("Eumidian Wastewaker") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect Cleric"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, you and defending player each discard a card or sacrifice a " +
        "permanent. You draw a card for each land card put into a graveyard this way.\n" +
        "Encore {6}{B}{B} ({6}{B}{B}, Exile this card from your graveyard: For each opponent, create a " +
        "token copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            // Both players choose before either card moves. Check the land type in the graveyard.
            val zones = listOf(Zone.HAND, Zone.BATTLEFIELD)
            val prompt = "Choose a card to discard or a permanent to sacrifice"
            val mine = chooseExactly(1, gather(CardSource.FromMultipleZones(zones)), prompt = prompt)
            val theirs = chooseExactly(
                1, gather(CardSource.FromMultipleZones(zones, Player.DefendingPlayer)),
                chooser = Chooser.DefendingPlayer, prompt = prompt
            )
            val hand = GameObjectFilter.Any.withStatePredicate(StatePredicate.InZone(Zone.HAND))
            val (myCard, myPermanent) = filterSplit(mine, hand)
            val (theirCard, theirPermanent) = filterSplit(theirs, hand)
            discard(myCard)
            discard(theirCard, Player.DefendingPlayer)
            sacrifice(myPermanent)
            sacrifice(theirPermanent)
            val land = GameObjectFilter.Land.nontoken().withStatePredicate(StatePredicate.InZone(Zone.GRAVEYARD))
            run(Effects.DrawCards(filter(mine, land).count + filter(theirs, land).count))
        }
    }

    encore("{6}{B}{B}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ee18d18-0167-4caa-adad-9d4435689c80.jpg?1783906065"
        ruling("2025-07-25", "Opponents who have left the game aren’t counted when determining how many tokens to create.")
        ruling("2025-07-25", "You’ll draw cards equal to the number of land cards put into graveyards from the discards and sacrifices. Only count the cards that are land cards in the graveyard. If a player sacrifices a land token, you won’t draw a card for it. Similarly, if a player sacrifices Ashaya, Soul of the Wild (which has an ability that makes it a land on the battlefield), it is a creature card in the graveyard, not a land card, so you won’t draw a card for it.")
        ruling("2025-07-25", "Exiling the card with encore is a cost to activate the encore ability. Once you announce that you’re activating it, no player may take actions until you’ve finished. They can’t try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2025-07-25", "If one of the tokens somehow is under another player’s control as the delayed triggered ability resolves, you can’t sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2025-07-25", "Each token must attack the appropriate player if able.")
        ruling("2025-07-25", "When Eumidian Wastewaker’s first ability resolves, you choose to discard a card or sacrifice a permanent, and then defending player chooses to discard a card or sacrifice a permanent. If one of those players can’t discard a card (such as by having no cards in hand), that player must sacrifice a permanent.")
        ruling("2025-07-25", "Encore is an activated ability that functions from the graveyard. “Encore [cost]” means “[Cost], Exile this card from your graveyard: For each opponent, create a token that’s a copy of this card that attacks that opponent this turn if able. The tokens gain haste. Sacrifice them at the beginning of the next end step. Activate only as a sorcery.”")
        ruling("2025-07-25", "If one of the tokens can’t attack for any reason (such as being tapped), then it doesn’t attack. If there’s a cost associated with having it attack, you aren’t forced to pay that cost, so it doesn’t have to attack in that case either.")
        ruling("2025-07-25", "The tokens copy only what’s on the original card. Effects that modified that creature when it was previously on the battlefield won’t be copied.")
        ruling("2025-07-25", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don’t have to pay that cost unless you want to attack that player.")
    }
}
