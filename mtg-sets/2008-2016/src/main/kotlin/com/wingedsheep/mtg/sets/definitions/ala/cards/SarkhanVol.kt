package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sarkhan Vol
 * {2}{R}{G}
 * Legendary Planeswalker — Sarkhan
 * Loyalty 4
 * +1: Creatures you control get +1/+1 and gain haste until end of turn.
 * −2: Gain control of target creature until end of turn. Untap that creature. It gains haste until end of turn.
 * −6: Create five 4/4 red Dragon creature tokens with flying.
 *
 * The −2 is the Threaten shape (Take for a Ride); the −6 mints Broodmate Dragon's ALA Dragon token.
 */
val SarkhanVol = card("Sarkhan Vol") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Planeswalker — Sarkhan"
    startingLoyalty = 4
    oracleText = "+1: Creatures you control get +1/+1 and gain haste until end of turn.\n" +
        "−2: Gain control of target creature until end of turn. Untap that creature. It gains haste until end of turn.\n" +
        "−6: Create five 4/4 red Dragon creature tokens with flying."

    loyaltyAbility(+1) {
        effect = Patterns.Group.pumpAndGrantToAll(1, 1, Keyword.HASTE, Filters.Group.creaturesYouControl)
    }

    loyaltyAbility(-2) {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GainControl(creature, Duration.EndOfTurn) then
            Effects.Untap(creature) then
            Effects.GrantKeyword(Keyword.HASTE, creature)
    }

    loyaltyAbility(-6) {
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Dragon"),
            keywords = setOf(Keyword.FLYING),
            count = 5,
            imageUri = "https://cards.scryfall.io/normal/front/c/b/cbb3e91d-9cae-49c8-ba92-087ad8171b9d.jpg"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "191"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce89ded2-db31-43c0-b00c-999d5d3fa5c6.jpg?1783942540"
    }
}
