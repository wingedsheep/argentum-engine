package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HorobisWhisper = card("Horobi's Whisper") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "If you control a Swamp, destroy target nonblack creature.\n" +
        "Splice onto Arcane—Exile four cards from your graveyard. (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice(Costs.additional.ExileCards(count = 4))

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.If(
            Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.SWAMP)),
            Effects.Destroy(t)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aad5179-4b73-498e-85c5-1fc363d26223.jpg?1783944199"
        ruling("2005-02-01", "Horobi’s Whisper can target a creature even if you don’t control a Swamp, but the spell does nothing.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
    }
}
