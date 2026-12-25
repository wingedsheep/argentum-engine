package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SivitriDragonMaster = card("Sivitri, Dragon Master") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Planeswalker — Sivitri"
    oracleText = "+1: Until your next turn, creatures can't attack you or planeswalkers you control unless their " +
        "controller pays 2 life for each of those creatures.\n" +
        "−3: Search your library for a Dragon card, reveal it, put it into your hand, then shuffle.\n" +
        "−7: Destroy all non-Dragon creatures.\n" +
        "Sivitri, Dragon Master can be your commander."

    startingLoyalty = 4

    loyaltyAbility(+1) {
        effect = Effects.GrantStaticAbility(
            ability = AttackTax(coversPlaneswalkers = true, lifePerAttacker = 2),
            target = EffectTarget.Controller,
            duration = Duration.UntilYourNextTurn
        )
    }

    loyaltyAbility(-3) {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype("Dragon"),
            count = 1,
            destination = SearchDestination.HAND,
            reveal = true,
            shuffleAfter = true
        )
    }

    loyaltyAbility(-7) {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.notSubtype(Subtype("Dragon")))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "43"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7505068-484e-4844-b3dd-89c28f18275d.jpg?1783921462"
        ruling("2022-09-09", "A player who controls a creature that “attacks if able” can decline to pay additional costs to have that creature attack. If they do and there’s no other player or planeswalker to attack, that creature simply doesn’t attack.")
        ruling("2022-09-09", "In a Two-Headed Giant game, creatures can attack your teammate and planeswalkers your teammate controls without requiring a life payment.")
    }
}
