package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoastlineMarauders = card("Coastline Marauders") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Pirate"
    power = 0
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever this creature attacks, it gets +1/+0 until end of turn for each land defending player " +
        "controls.\n" +
        "Encore {4}{R}{R} ({4}{R}{R}, Exile this card from your graveyard: For each opponent, create a " +
        "token copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Land).count(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    encore("{4}{R}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "J.P. Targete"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a47e6bc-422a-4627-b21e-5a042193bed0.jpg?1783928819"
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "The bonus Coastline Marauders receives is determined by the player it's attacking. Lands controlled by other defending players won't be counted.")
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2020-11-10", "If Coastline Marauders is attacking a planeswalker, that planeswalker's controller is the defending player.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
