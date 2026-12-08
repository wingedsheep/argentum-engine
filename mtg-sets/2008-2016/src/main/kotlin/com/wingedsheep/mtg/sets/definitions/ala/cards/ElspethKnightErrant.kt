package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

private const val ELSPETH_KNIGHT_ERRANT_EMBLEM =
    "Artifacts, creatures, enchantments, and lands you control have indestructible."

/**
 * Elspeth, Knight-Errant - {2}{W}{W}
 * Legendary Planeswalker — Elspeth
 * Starting Loyalty: 4
 *
 * +1: Create a 1/1 white Soldier creature token.
 * +1: Target creature gets +3/+3 and gains flying until end of turn.
 * −8: You get an emblem with "Artifacts, creatures, enchantments, and lands you control have
 *     indestructible."
 *
 * The emblem is a standing grant over a type union, so permanents that enter (or become one of
 * those types) after the emblem is created are covered too; planeswalkers are not.
 */
val ElspethKnightErrant = card("Elspeth, Knight-Errant") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Elspeth"
    startingLoyalty = 4
    oracleText = "+1: Create a 1/1 white Soldier creature token.\n" +
        "+1: Target creature gets +3/+3 and gains flying until end of turn.\n" +
        "−8: You get an emblem with \"$ELSPETH_KNIGHT_ERRANT_EMBLEM\""

    loyaltyAbility(+1) {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/9/2/927580e6-353a-46bb-ac05-52a5fa78a959.jpg?1783942526",
        )
        description = "Create a 1/1 white Soldier creature token."
    }

    loyaltyAbility(+1) {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, creature) then
            Effects.GrantKeyword(Keyword.FLYING, creature)
        description = "Target creature gets +3/+3 and gains flying until end of turn."
    }

    loyaltyAbility(-8) {
        effect = Effects.CreatePermanentEmblem(
            groupFilter = GroupFilter(
                (GameObjectFilter.Artifact or GameObjectFilter.Creature or
                    GameObjectFilter.Enchantment or GameObjectFilter.Land).youControl()
            ),
            grantedKeywords = listOf(Keyword.INDESTRUCTIBLE.name),
            emblemDescription = ELSPETH_KNIGHT_ERRANT_EMBLEM,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44c52e52-2b1c-4ca8-ab6d-20d97a342704.jpg?1783942583"

        ruling("2013-07-01", "Lethal damage and effects that say \"destroy\" won't cause a permanent with indestructible to be put into the graveyard. However, a permanent with indestructible can be put into the graveyard for a number of reasons. The most likely reasons are if it's sacrificed, if it's a creature whose toughness is 0 or less, or if it's an Aura that's either unattached or attached to something illegal.")
    }
}
