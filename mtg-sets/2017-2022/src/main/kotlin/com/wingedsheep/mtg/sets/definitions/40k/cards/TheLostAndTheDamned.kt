package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val TheLostAndTheDamned = card("The Lost and the Damned") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment"
    oracleText = "Whenever a land you control enters from anywhere other than your hand or you cast a spell from " +
        "anywhere other than your hand, create a 3/3 red Spawn creature token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        triggerRestriction = Conditions.Not(Conditions.TriggeringEntityEnteredOrWasCastFrom(Zone.HAND))
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Spawn"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/e/e/eea89316-1205-4a73-be33-ac2a433edb41.jpg?1783920659"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Spawn"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/e/e/eea89316-1205-4a73-be33-ac2a433edb41.jpg?1783920659"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Henry Peters"
        flavorText = "The gods of Chaos bestow gifts of mutations upon their champions. Too many of these gifts transform their bearer into mindless, writhing chaos spawn."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a53cf96-b47f-48f0-b9cc-3330ae546a87.jpg?1783920844"
    }
}
