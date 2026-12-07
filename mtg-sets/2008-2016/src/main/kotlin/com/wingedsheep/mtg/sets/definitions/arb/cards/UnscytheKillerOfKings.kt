package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Unscythe, Killer of Kings — Alara Reborn #114
 * {U}{B}{B}{R} · Legendary Artifact — Equipment · Rare
 *
 * Equipped creature gets +3/+3 and has first strike.
 * Whenever a creature dealt damage by equipped creature this turn dies, you may exile that card.
 * If you do, create a 2/2 black Zombie creature token.
 * Equip {2}
 *
 * Modelling notes:
 * - The trigger is Scythe of the Wretched's `Triggers.attached.damagedCreatureDies()`: the damage
 *   record is read off whatever the Equipment is attached to when the creature dies, which is exactly
 *   the card's first ruling (only the currently equipped creature is checked).
 * - "You may exile that card. If you do, …" is Nightmare Shepherd's `May(IfYouDo(exile pipeline))`.
 *   The pipeline gathers the dead card from wherever it is; a token (gone by resolution) or a card
 *   removed from the graveyard in response gathers nothing, so nothing is exiled and no Zombie is
 *   made (third ruling).
 */
val UnscytheKillerOfKings = card("Unscythe, Killer of Kings") {
    manaCost = "{U}{B}{B}{R}"
    colorIdentity = "BRU"
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+3 and has first strike.\n" +
        "Whenever a creature dealt damage by equipped creature this turn dies, you may exile that card. " +
        "If you do, create a 2/2 black Zombie creature token.\n" +
        "Equip {2}"

    // "Equipped creature gets +3/+3 and has first strike."
    staticAbility {
        ability = ModifyStats(3, 3)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    // "Whenever a creature dealt damage by equipped creature this turn dies, you may exile that card.
    // If you do, create a 2/2 black Zombie creature token."
    triggeredAbility {
        trigger = Triggers.attached.damagedCreatureDies()
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Pipeline {
                    exile(gather(CardSource.Entity(EffectTarget.TriggeringEntity)))
                },
                then = Effects.CreateToken(
                    power = 2,
                    toughness = 2,
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Zombie"),
                    imageUri = "https://cards.scryfall.io/normal/front/f/7/f7a49477-b7b5-4f0e-885f-e1d2b580c52e.jpg?1789754539"
                ),
            )
        )
        description = "Whenever a creature dealt damage by equipped creature this turn dies, you may " +
            "exile that card. If you do, create a 2/2 black Zombie creature token."
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc647ef4-1f17-4b8b-a312-60d548347d12.jpg?1783942416"
        ruling(
            "2009-05-01",
            "Whenever a creature is put into a graveyard from the battlefield, check whether that creature " +
                "had been dealt damage this turn by the creature that Unscythe is currently attached to. If " +
                "so, Unscythe's second ability will trigger. This is true even if Unscythe wasn't attached " +
                "to the creature at the time it dealt that damage. Only the currently equipped creature is " +
                "checked, not any creatures that Unscythe may have been attached to earlier in the turn."
        )
        ruling(
            "2009-05-01",
            "Unscythe's second ability cares about any damage, not just combat damage."
        )
        ruling(
            "2009-05-01",
            "If Unscythe's second ability triggers, but the creature that was put into a graveyard is " +
                "somehow removed from the graveyard in response (or it was a token), it won't be able to " +
                "be exiled with Unscythe's ability. You won't get a Zombie token."
        )
    }
}
