package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Inspired Sprite — Morningtide #37
 * {3}{U} · Creature — Faerie Wizard · 2/2
 *
 * Flash
 * Flying
 * Whenever you cast a Wizard spell, you may untap this creature.
 * {T}: Draw a card, then discard a card.
 *
 * The cast trigger matches the *spell's* subtype, so Kindred Wizard spells count too.
 */
val InspiredSprite = card("Inspired Sprite") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\nFlying\nWhenever you cast a Wizard spell, you may untap this creature.\n" +
        "{T}: Draw a card, then discard a card."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype(Subtype.WIZARD))
        effect = Effects.May(Effects.Untap(EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1) then Patterns.Hand.discardCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/0960dc0a-907b-4e02-a0b5-dd2613be8e65.jpg"
    }
}
