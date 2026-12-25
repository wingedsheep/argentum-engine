package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encoreAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AraumiOfTheDeadTide = card("Araumi of the Dead Tide") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Merfolk Wizard"
    power = 1
    toughness = 4
    oracleText = "{T}, Exile cards from your graveyard equal to the number of opponents you have: Target creature " +
        "card in your graveyard gains encore until end of turn. The encore cost is equal to its mana cost. " +
        "(Exile the creature card and pay its mana cost: For each opponent, create a token copy that " +
        "attacks that opponent this turn if able. They gain haste. Sacrifice them at the beginning of the " +
        "next end step. Activate only as a sorcery.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileXFromGraveyard())
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.GrantActivatedAbility(encoreAbility(), t)
        xDefinedAs = DynamicAmounts.playerCount()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "267"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48b597dd-f6eb-45da-977d-453e8c1433cc.jpg?1783928779"
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "If the creature card has {X} in its mana cost, you can choose any value for X, but the value you choose won't apply to the tokens that are created. X will be 0 for those tokens.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
