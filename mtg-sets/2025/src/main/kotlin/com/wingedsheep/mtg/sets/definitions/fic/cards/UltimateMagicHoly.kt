package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val UltimateMagicHoly = card("Ultimate Magic: Holy") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Permanents you control gain indestructible until end of turn. If this spell was cast from exile, " +
        "prevent all damage that would be dealt to you this turn.\n" +
        "Foretell {2}{W} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    spell {
        effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter.AllPermanentsYouControl) then
            Effects.If(Conditions.WasCastFromZone(Zone.EXILE), Effects.PreventDamage())
    }

    keywordAbility(KeywordAbility.foretell("{2}{W}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Ashley Mackenzie"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fdb8414-2f08-42fb-ae0a-c7f0af1e144e.jpg?1783906364"
        ruling("2025-06-06", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2025-06-06", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2025-06-06", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant, you'll have to wait until your next turn to cast it.")
    }
}
