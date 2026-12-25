package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encoreAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WireSurgeons = card("Wire Surgeons") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Artificer"
    power = 6
    toughness = 5
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Each artifact creature card in your graveyard has encore. Its encore cost is equal to its mana " +
        "cost. (Exile it and pay its mana cost: For each opponent, create a token copy that attacks that " +
        "opponent this turn if able. They gain haste. Sacrifice them at the beginning of the next end " +
        "step. Activate only as a sorcery.)"

    keywords(Keyword.FEAR)

    staticAbility {
        ability = GrantActivatedAbility(
            encoreAbility(), GroupFilter(GameObjectFilter.ArtifactCreature.ownedByYou()), recipientZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/6590bb3c-7613-457f-a028-d7cda3cd6eb4.jpg?1783919720"
        ruling("2022-10-14", "Exiling the card with encore is a cost to activate the ability. Once you announce that you’re activating it, no player may take actions until you’ve finished. They can’t try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2022-10-14", "The tokens copy only what’s on the original card. Effects that modified that creature when it was previously on the battlefield won’t be copied.")
        ruling("2022-10-14", "Opponents who have left the game aren’t counted when determining how many tokens to create.")
        ruling("2022-10-14", "If an effect stops a token from attacking a specific player, that token can attack any player or planeswalker, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don’t have to pay that cost unless you want to attack that player.")
        ruling("2022-10-14", "Each token must attack the appropriate player if able.")
        ruling("2022-10-14", "If one of the tokens somehow is under another player’s control as the delayed triggered ability resolves, you can’t sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2022-10-14", "If one of the tokens can’t attack for any reason (such as being tapped), then it doesn’t attack. If there’s a cost associated with having it attack, you aren’t forced to pay that cost, so it doesn’t have to attack in that case either.")
    }
}
