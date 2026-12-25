package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AngelOfIndemnity = card("Angel of Indemnity") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Warrior"
    power = 5
    toughness = 5
    oracleText = "Flying, lifelink\n" +
        "When this creature enters, return target permanent card with mana value 4 or less from your " +
        "graveyard to the battlefield.\n" +
        "Encore {6}{W}{W} ({6}{W}{W}, Exile this card from your graveyard: For each opponent, create a " +
        "token copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Permanent.manaValueAtMost(4).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    encore("{6}{W}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Denman Rooke"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d8b415e-d077-4548-9738-15d8828e49e3.jpg?1783911971"
        ruling("2024-04-12", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2024-04-12", "If you return an Aura this way, you choose what the Aura will enchant just before it enters the battlefield. An Aura returning to the battlefield this way doesn't target the player or permanent it will enchant, so permanents or players with hexproof may be chosen; however, the chosen recipient must be able to legally be enchanted by the Aura, so a player or permanent with protection from one of the Aura's qualities can't be chosen this way. If there's nothing legal for the Aura to enchant, it stays in the graveyard.")
        ruling("2024-04-12", "If the mana cost of a card in your graveyard includes {X}, X is 0 for the purpose of determining its mana value.")
        ruling("2024-04-12", "A permanent card is an artifact, battle, creature, enchantment, land, or planeswalker card.")
        ruling("2024-04-12", "Each token must attack the appropriate player if able.")
        ruling("2024-04-12", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
        ruling("2024-04-12", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2024-04-12", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2024-04-12", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2024-04-12", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
    }
}
