package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BriarbladeAdept = card("Briarblade Adept") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elf Assassin"
    power = 3
    toughness = 4
    oracleText = "Whenever this creature attacks, target creature an opponent controls gets -1/-1 until end of turn.\n" +
        "Encore {3}{B} ({3}{B}, Exile this card from your graveyard: For each opponent, create a token " +
        "copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.opponentControls())
        effect = Effects.ModifyStats(-1, -1, t)
    }

    encore("{3}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Uriah Voth"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d3fb5f1-baf5-4934-aac7-ffbaa85b2428.jpg?1783928844"
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
