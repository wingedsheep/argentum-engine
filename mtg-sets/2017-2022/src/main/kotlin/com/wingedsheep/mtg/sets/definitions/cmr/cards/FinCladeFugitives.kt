package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FinCladeFugitives = card("Fin-Clade Fugitives") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Salamander Rogue"
    power = 7
    toughness = 4
    oracleText = "This creature can't be blocked by creatures with power 2 or less.\n" +
        "Encore {4}{G} ({4}{G}, Exile this card from your graveyard: For each opponent, create a token " +
        "copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    staticAbility {
        ability = CantBeBlockedBy(blockerFilter = GameObjectFilter.Creature.powerAtMost(2), filter = GroupFilter.source())
    }

    encore("{4}{G}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "227"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3eb7af70-e024-44bf-a52b-209074b005a3.jpg?1783928795"
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "Once a creature with power 3 or greater has blocked this creature, changing the power of the blocking creature won't cause this creature to become unblocked.")
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
