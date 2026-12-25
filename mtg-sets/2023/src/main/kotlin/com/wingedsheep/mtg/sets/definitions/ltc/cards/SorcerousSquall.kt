package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination

val SorcerousSquall = card("Sorcerous Squall") {
    manaCost = "{6}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)\n" +
        "Target opponent mills nine cards, then you may cast an instant or sorcery spell from that " +
        "player's graveyard without paying its mana cost. If that spell would be put into a graveyard, " +
        "exile it instead."

    keywords(Keyword.DELVE)

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            mill(9, t.asPlayer)
            val cards = gather(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.InstantOrSorcery)
            val chosen = chooseUpTo(1, from = cards, prompt = "Cast an instant or sorcery without paying its mana cost")
            run(Effects.CastFromCollectionWithoutPayingCost(chosen, insteadOfGraveyard = AfterResolveDestination.EXILE))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "504"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c06274ff-892e-418b-8ba5-4d3b3231e327.jpg?1783914197"
        ruling("2023-11-03", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-11-03", "If you cast an instant or sorcery spell, you do so as part of the resolution of Sorcerous Squall. You can't wait to cast one later in the turn. Timing restrictions based on a spell's type are ignored.")
        ruling("2023-11-03", "If you cast a spell \"without paying its mana cost\", you can't pay any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2023-11-03", "Delve doesn't change a spell's mana cost or mana value. For example, Sorcerous Squall's mana value is 9 even if you exiled three cards to cast it.")
        ruling("2023-11-03", "You can exile cards to pay only for generic mana, and you can't exile more cards than the generic mana requirement of a spell with delve. For example, you can't exile more than six cards from your graveyard to cast Sorcerous Squall unless an effect has increased its cost.")
        ruling("2023-11-03", "Because delve isn't an alternative cost, it can be used in conjunction with alternative costs, such as flashback. It can also be used to pay for additional costs that include generic mana.")
    }
}
