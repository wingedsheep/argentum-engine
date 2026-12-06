package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pyromancer Ascension — Zendikar #143
 * {1}{R} · Enchantment · Rare
 *
 * Whenever you cast an instant or sorcery spell that has the same name as a card in your
 * graveyard, you may put a quest counter on this enchantment.
 * Whenever you cast an instant or sorcery spell while this enchantment has two or more quest
 * counters on it, you may copy that spell. You may choose new targets for the copy.
 *
 * Modeling notes:
 *  - The same-name requirement qualifies the cast event, so it lives in the trigger's spell filter
 *    (`sharingNameWithCardInYour(Zone.GRAVEYARD)`, evaluated with the caster as "you" — the
 *    Dragonlord Kolaghan shape). It is *not* an intervening "if": per the rulings the counter is
 *    still added if the graveyard card leaves or the spell is countered before resolution. A spell
 *    cast from the graveyard has already moved to the stack, so only *another* same-named card
 *    there counts, as the flashback ruling says.
 *  - "While … two or more quest counters" is a [triggerRestriction] — checked only as the spell is
 *    cast, never on resolution: the spell that adds the second counter can't be copied, and
 *    removing the Ascension in response doesn't stop a copy.
 *  - The copy reads the triggering spell through last-known information, so it's created even if
 *    the original was countered; `CopyTargetSpell` lets the controller choose new targets.
 */
val PyromancerAscension = card("Pyromancer Ascension") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast an instant or sorcery spell that has the same name as a card in " +
        "your graveyard, you may put a quest counter on this enchantment.\n" +
        "Whenever you cast an instant or sorcery spell while this enchantment has two or more quest " +
        "counters on it, you may copy that spell. You may choose new targets for the copy."

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.InstantOrSorcery.sharingNameWithCardInYour(Zone.GRAVEYARD)
        )
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
        description = "Whenever you cast an instant or sorcery spell that has the same name as a card " +
            "in your graveyard, you may put a quest counter on this enchantment."
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        triggerRestriction = Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 2)
        optional = true
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
        description = "Whenever you cast an instant or sorcery spell while this enchantment has two or " +
            "more quest counters on it, you may copy that spell. You may choose new targets for the copy."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/288d624e-d72e-4a4b-bb74-5a8b0b2e3cb0.jpg?1783942141"
        ruling(
            "2017-03-14",
            "If either of Pyromancer Ascension's abilities triggers, it will go on the stack on top of the " +
                "spell that caused it to trigger. The ability will resolve first. If it's Pyromancer " +
                "Ascension's second ability that triggered, the copy it creates will also resolve before the " +
                "original spell. The copy is created even if the original spell has been countered.",
        )
        ruling(
            "2017-03-14",
            "If Pyromancer Ascension's first ability triggers, you'll put a quest counter on it even if the " +
                "card in your graveyard leaves your graveyard by the time the ability resolves or if the " +
                "spell you cast is countered.",
        )
        ruling(
            "2017-03-14",
            "If you cast an instant or sorcery spell from your graveyard (due to an ability such as " +
                "flashback, for example), Pyromancer Ascension's first ability won't trigger unless another " +
                "card with the same name is in your graveyard.",
        )
        ruling(
            "2017-03-14",
            "The second ability triggers only if Pyromancer Ascension already has two quest counters on it " +
                "at the time you cast an instant or sorcery spell. This means a spell can't cause the second " +
                "counter to be put on Pyromancer Ascension and then become copied. It also means a player " +
                "can't remove Pyromancer Ascension in response to you casting an instant or sorcery spell in " +
                "order to prevent the ability from triggering.",
        )
        ruling(
            "2017-03-14",
            "Pyromancer Ascension's second ability can copy any instant or sorcery spell, not just one with " +
                "targets.",
        )
        ruling(
            "2017-03-14",
            "The copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player " +
                "casts a spell won't trigger.",
        )
    }
}
