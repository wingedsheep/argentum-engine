package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.dsl.encoreAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SliverGravemother = card("Sliver Gravemother") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Sliver"
    power = 6
    toughness = 6
    oracleText = "The \"legend rule\" doesn't apply to Slivers you control.\n" +
        "Each Sliver creature card in your graveyard has encore {X}, where X is its mana value.\n" +
        "Encore {5} ({5}, Exile this card from your graveyard: For each opponent, create a token copy that " +
        "attacks that opponent this turn if able. They gain haste. Sacrifice them at the beginning of the " +
        "next end step. Activate only as a sorcery.)"

    staticAbility {
        ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Permanent.withSubtype("Sliver"))
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = encoreAbility(useManaValue = true),
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").ownedByYou()),
            recipientZone = Zone.GRAVEYARD
        )
    }

    encore("{5}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "707"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f5d253e-9eb2-423c-90ee-68f27ec6bf88.jpg?1783915490"
        ruling("2023-07-28", "The \"legend rule\" is the rule that states that if a player controls two or more legendary permanents with the same name, that player chooses one of them, and the rest are put into their owners' graveyards.")
        ruling("2023-07-28", "Each token must attack the appropriate player if able.")
        ruling("2023-07-28", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2023-07-28", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
        ruling("2023-07-28", "While the \"legend rule\" doesn't apply to Slivers you control, you can control any number of legendary Slivers with the same name and none of them will be put into the graveyard.")
        ruling("2023-07-28", "If you control more than one legendary Sliver with the same name and the \"legend rule\" begins applying to them again (perhaps because Sliver Gravemother leaves the battlefield) you'll immediately have to comply with the rule and put all but one of those Slivers into the graveyard.")
        ruling("2023-07-28", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2023-07-28", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2023-07-28", "Opponents who have left the game aren't counted when determining how many tokens to create.")
    }
}
