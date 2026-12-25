package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PyreticCharge = card("Pyretic Charge") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Discard your hand, then draw four cards. For each card discarded this way, creatures you control " +
        "get +1/+0 until end of turn.\n" +
        "Plot {3}{R} (You may pay {3}{R} and exile this card from your hand. Cast it as a sorcery on a " +
        "later turn without paying its mana cost. Plot only as a sorcery.)"

    spell {
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val discarded = moveTracked(hand, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Discard)
            run(Effects.DrawCards(4))
            run(Patterns.Group.modifyStatsForAll(discarded.count, DynamicAmounts.fixed(0), GroupFilter.AllCreaturesYouControl))
        }
    }

    keywordAbility(KeywordAbility.plot("{3}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc7a4733-63d9-4b47-8a2e-85d30fe82569.jpg?1783911965"
        ruling("2024-04-12", "If you’re casting a plotted card from exile without paying its mana cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the plotted card has any mandatory additional costs, those must still be paid to cast the spell.")
        ruling("2024-04-12", "Plot abilities are written “Plot [cost],” which means “Any time you have priority during your main phase while the stack is empty, you may pay [cost] and exile this card from your hand. It becomes plotted.”")
        ruling("2024-04-12", "If a plotted card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-04-12", "You can’t cast a plotted card on the same turn it became plotted. On any future turn, you may cast that card from exile without paying its mana cost during your main phase while the stack is empty.")
        ruling("2024-04-12", "Exiling a card using its plot ability is a special action. Once you announce you’re taking that action, no other player can respond by trying to remove that card from your hand.")
        ruling("2024-04-12", "Pyretic Charge affects only creatures you control at the time it resolves. Creatures you begin to control later in the turn and noncreature permanents that become creatures later in the turn won’t get +1/+0 for each card discarded this way.")
    }
}
