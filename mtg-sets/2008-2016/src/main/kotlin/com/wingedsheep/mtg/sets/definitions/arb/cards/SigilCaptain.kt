package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sigil Captain — Alara Reborn #77
 * {1}{G}{W}{W} · Creature — Rhino Soldier · 3/3
 *
 * Whenever a creature you control enters, if that creature is 1/1, put two +1/+1 counters on it.
 *
 * "If that creature is 1/1" is an intervening-if on the entering creature's projected power and
 * toughness (Temur War Shaman's `EntityMatches(TriggeringEntity, …)` shape, with Sword of the Meek's
 * 1/1 filter): checked when the creature enters — so counters it enters with and anthems count — and
 * again on resolution, so a second Captain's trigger does nothing once the first has made it 3/3
 * (rulings). "A creature you control" includes the Captain itself if it somehow enters as a 1/1.
 */
val SigilCaptain = card("Sigil Captain") {
    manaCost = "{1}{G}{W}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Rhino Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever a creature you control enters, if that creature is 1/1, put two +1/+1 " +
        "counters on it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        interveningIf = Conditions.EntityMatches(
            EffectTarget.TriggeringEntity,
            GameObjectFilter.Creature.power(1).withCardPredicate(CardPredicate.ToughnessEquals(1))
        )
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.TriggeringEntity)
        description = "Whenever a creature you control enters, if that creature is 1/1, put two +1/+1 " +
            "counters on it."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Howard Lyon"
        flavorText = "\"One sigil awarded for valor, the other awarded for surviving Hellkite's Pass.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f767f262-57fd-4479-b719-189942ddfd9e.jpg?1783942425"
        ruling(
            "2009-05-01",
            "Sigil Captain's ability has an \"intervening 'if' clause.\" That means (1) the ability won't " +
                "trigger at all unless the creature that enters under your control is 1/1, and (2) the " +
                "ability will do nothing unless that creature is still 1/1 at the time the ability resolves."
        )
        ruling(
            "2009-05-01",
            "For that reason, two Sigil Captains don't work well together. When a 1/1 creature enters " +
                "under your control, the abilities of both Sigil Captains will trigger. When the first " +
                "resolves, two +1/+1 counters are put on the 1/1 creature. When the second resolves, it " +
                "will do nothing because the creature that entered is now 3/3."
        )
        ruling(
            "2009-05-01",
            "Sigil Captain's ability checks a creature's initial power and toughness upon being put on the " +
                "battlefield, so it will take into account counters that it enters with and static " +
                "abilities that may give it a continuous power boost once it's on the battlefield (such as " +
                "the one on Glorious Anthem). After the creature is already on the battlefield, changing " +
                "its power and toughness to 1/1 with a spell, activated ability, or triggered ability won't " +
                "allow this ability to trigger; it's too late by then."
        )
        ruling(
            "2009-05-01",
            "If, for some reason, Sigil Captain enters as a 1/1 creature (due to a pair of Engineered " +
                "Plagues, for example), it will cause its own ability to trigger."
        )
    }
}
