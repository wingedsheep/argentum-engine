package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoryosVengeance = card("Goryo's Vengeance") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "Return target legendary creature card from your graveyard to the battlefield. That creature gains " +
        "haste. Exile it at the beginning of the next end step.\n" +
        "Splice onto Arcane {2}{B} (As you cast an Arcane spell, you may reveal this card from your hand " +
        "and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice("{2}{B}")

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard.legendary())
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
            Effects.GrantKeyword(Keyword.HASTE, t, Duration.Permanent) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Exile(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/3027e6c5-eed3-44e7-bb12-67569721af99.jpg?1783944199"
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word \"target\" on the resulting spell.")
        ruling("2013-06-07", "If all of the spell's targets are illegal when the spell tries to resolve, it won't resolve and none of its effects will happen.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "A card with a splice ability can't be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2018-12-07", "If the returned creature leaves the battlefield before the end step, it will remain in its current zone. It won't be exiled.")
    }
}
