package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Essence of the Wild
 * {3}{G}{G}{G}
 * Creature — Avatar
 * 6/6
 * Creatures you control enter as a copy of this creature.
 *
 * A printed [EntersAsCopy] whose `copyOf` is [EffectTarget.Self]: it is read off the battlefield as
 * each other creature (card or token) enters under your control, so Essence of the Wild itself
 * enters as its printed self. As a copy effect it applies before the entrant's own as-enters
 * replacements, so a Clone still ends up an Essence and printed enters-tapped / enters-with-counters
 * riders are gone by the time they would apply (rulings).
 */
val EssenceOfTheWild = card("Essence of the Wild") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Avatar"
    power = 6
    toughness = 6
    oracleText = "Creatures you control enter as a copy of this creature."

    replacementEffect(
        EntersAsCopy(
            optional = false,
            copyOf = EffectTarget.Self,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.youControl(),
                to = Zone.BATTLEFIELD,
            ),
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "178"
        artist = "Terese Nielsen"
        flavorText = "Wander too far into the wild and it may take you for its own."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/dec48cba-1b5d-44e7-9e25-16922dedb67d.jpg?1783940920"

        ruling(
            "2011-09-22",
            "If you control more than one Essence of the Wild, creatures you control will enter as a " +
                "copy of the one whose copy effect you apply last.",
        )
        ruling(
            "2011-09-22",
            "Creatures you control don't copy whether Essence of the Wild is tapped or untapped, whether " +
                "it has any counters on it or any Auras and Equipment attached to it, or any non-copy " +
                "effects that have changed its power, toughness, types, color, or so on.",
        )
        ruling(
            "2011-09-22",
            "Because creatures you control enter as copies of Essence of the Wild, any \"enters\" " +
                "triggered abilities printed on such creatures won't trigger.",
        )
        ruling(
            "2011-09-22",
            "If a creature such as Clone is entering under your control, there will be two copy effects " +
                "to apply: the creature's own and Essence of the Wild's. No matter what order these " +
                "effects are applied, the creature will be a copy of Essence of the Wild when it enters.",
        )
        ruling(
            "2011-09-22",
            "Other \"enters\" replacement abilities printed on the creature entering won't be applied " +
                "because the creature will already be Essence of the Wild at that point. For example, a " +
                "creature that normally enters tapped will enter as an untapped Essence of the Wild, and " +
                "a creature that would normally enter with counters on it will enter as an Essence of " +
                "the Wild with no counters.",
        )
    }
}
