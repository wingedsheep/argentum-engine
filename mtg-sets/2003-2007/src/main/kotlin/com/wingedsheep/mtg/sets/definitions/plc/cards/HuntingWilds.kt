package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hunting Wilds — Planar Chaos #130
 * {3}{G} · Sorcery
 *
 * Kicker {3}{G} (You may pay an additional {3}{G} as you cast this spell.)
 * Search your library for up to two Forest cards, put them onto the battlefield tapped, then shuffle.
 * If this spell was kicked, untap all Forests put onto the battlefield this way. They become 3/3
 * green creatures with haste that are still lands.
 *
 * The search is an inline pipeline (as on Rampaging Growth) so "put onto the battlefield this way"
 * can be named: `moveTracked` records the Forests that actually entered. Any Forest card qualifies,
 * not just basics. Kicked, that collection is untapped and each member permanently becomes a 3/3
 * green creature with haste — `BecomeCreature` adds the creature type and base P/T without removing
 * the land types (Primal Adversary's shape), and the 2007 ruling makes the animation permanent.
 */
val HuntingWilds = card("Hunting Wilds") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Kicker {3}{G} (You may pay an additional {3}{G} as you cast this spell.)\n" +
        "Search your library for up to two Forest cards, put them onto the battlefield tapped, then " +
        "shuffle.\n" +
        "If this spell was kicked, untap all Forests put onto the battlefield this way. They become " +
        "3/3 green creatures with haste that are still lands."

    keywordAbility(KeywordAbility.kicker("{3}{G}"))

    spell {
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST)),
                search = true
            )
            val found = chooseUpTo(
                2,
                from = searchable,
                prompt = "Search your library for up to two Forest cards to put onto the battlefield tapped"
            )
            val landed = moveTracked(
                found,
                CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped)
            )
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
            ifThen(Conditions.WasKicked) {
                run(Effects.TapCollection(landed, tap = false))
                run(
                    Effects.ForEachInCollection(
                        landed,
                        Effects.BecomeCreature(
                            target = EffectTarget.IterationEntity,
                            power = 3,
                            toughness = 3,
                            keywords = setOf(Keyword.HASTE),
                            colors = setOf("GREEN"),
                            duration = Duration.Permanent
                        )
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Steve Ellis"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4112e0d7-5451-4e3b-8c73-2d2024f45cd8.jpg?1783943143"
        ruling(
            "2024-11-08",
            "To determine a spell's total cost, start with the mana cost (or an alternative cost if " +
                "another card's effect allows you to pay one instead), add any cost increases (such as " +
                "kicker), then apply any cost reductions. The spell's mana value remains unchanged, no " +
                "matter what the total cost to cast it was."
        )
        ruling(
            "2024-11-08",
            "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a " +
                "permanent spell, the token the copy of that spell becomes when it enters is also kicked."
        )
        ruling(
            "2024-11-08",
            "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if " +
                "the original was."
        )
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling(
            "2024-11-08",
            "If you put a permanent with a kicker ability onto the battlefield without casting it, you " +
                "can't kick it."
        )
        ruling(
            "2009-10-01",
            "A noncreature permanent that turns into a creature is subject to the \"summoning sickness\" " +
                "rule: It can only attack, and its {T} abilities can only be activated, if its controller " +
                "has continuously controlled that permanent since the beginning of their most recent turn."
        )
        ruling(
            "2007-02-01",
            "If the Hunting Wilds is kicked, the Forests become creatures with haste permanently."
        )
    }
}
