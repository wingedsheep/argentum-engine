package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Jolrael, Empress of Beasts — Prophecy #115
 * {3}{G}{G} · Legendary Creature — Human Spellshaper · 3/3
 *
 * {2}{G}, {T}, Discard two cards: All lands target player controls become 3/3 creatures until end of
 * turn. They're still lands.
 *
 * The lands are locked in as the ability resolves, get no creature type, and keep their abilities
 * (rulings).
 */
val JolraelEmpressOfBeasts = card("Jolrael, Empress of Beasts") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Spellshaper"
    power = 3
    toughness = 3
    oracleText = "{2}{G}, {T}, Discard two cards: All lands target player controls become 3/3 creatures until end " +
        "of turn. They're still lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap, Costs.Discard(count = 2))
        val player = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Land.targetPlayerControls(player))
        ) { land ->
            Effects.BecomeCreature(target = land, power = 3, toughness = 3, duration = Duration.EndOfTurn)
        }
        description = "{2}{G}, {T}, Discard two cards: All lands target player controls become 3/3 creatures " +
            "until end of turn. They're still lands."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Matthew D. Wilson"
        flavorText = "\"I need no army. I have Jamuraa.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad0ea1c3-e920-467b-a3c8-a6b1097c3e8d.jpg?1783945773"
        ruling(
            "2008-08-01",
            "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be " +
                "activated, only if its controller has continuously controlled that permanent since the " +
                "beginning of their most recent turn. It doesn't matter how long the permanent has been a " +
                "creature."
        )
        ruling(
            "2004-10-04",
            "Only affects lands the target player controls when the ability resolves."
        )
        ruling(
            "2004-10-04",
            "The lands do not get a creature type."
        )
        ruling(
            "2004-10-04",
            "The lands retain their abilities."
        )
    }
}
