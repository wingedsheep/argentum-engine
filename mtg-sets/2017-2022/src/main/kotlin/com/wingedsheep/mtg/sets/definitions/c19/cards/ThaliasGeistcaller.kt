package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThaliasGeistcaller = card("Thalia's Geistcaller") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 1
    oracleText = "Lifelink\n" +
        "Whenever you cast a spell from your graveyard, create a 1/1 white Spirit creature token with " +
        "flying.\n" +
        "Sacrifice a Spirit: This creature gains indestructible until end of turn."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.casts(
            requires = setOf(
                SpellCastPredicate.CastFromZone(Zone.GRAVEYARD),
                SpellCastPredicate.SpellMatches(GameObjectFilter.Any.ownedByYou()),
            ),
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1ac09a7-239b-43af-ac7a-8c79618dc9e3.jpg?1783932832",
        )
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Spirit"))
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Sean Sevestre"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/4531482d-9238-40de-957e-61beb5700330.jpg?1783932814"
        ruling("2019-08-23", "The triggered ability of Thalia's Geistcaller will resolve before the spell that caused it to trigger but after targets have been chosen for that spell. It resolves even if that spell is countered.")
        ruling("2019-08-23", "You can sacrifice any Spirit you control to activate the last ability of Thalia's Geistcaller, not just a Spirit token it created.")
    }
}
