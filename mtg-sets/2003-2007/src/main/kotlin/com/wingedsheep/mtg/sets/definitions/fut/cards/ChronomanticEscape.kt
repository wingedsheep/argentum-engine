package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeAttackedBy
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chronomantic Escape
 * {4}{W}{W}
 * Sorcery
 * Until your next turn, creatures can't attack you. Exile Chronomantic Escape with three time
 * counters on it.
 * Suspend 3—{2}{W}
 *
 * "Creatures can't attack you" is a rule of combat held by the caster, not a change to the
 * creatures on the battlefield: the restriction is a player-held [CantBeAttackedBy] grant (Island
 * Sanctuary's shape), rechecked for every attacker as it is declared — so a hasty creature cast
 * after this resolves can't attack you either (2013-04-15 ruling), while your planeswalkers stay
 * attackable (2014-02-01 ruling). The spell then exiles itself suspended with three time counters.
 */
val ChronomanticEscape = card("Chronomantic Escape") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Until your next turn, creatures can't attack you. Exile Chronomantic Escape with three " +
        "time counters on it.\n" +
        "Suspend 3—{2}{W} (Rather than cast this card from your hand, you may pay {2}{W} and exile it with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{2}{W}", 3))

    spell {
        effect = Effects.GrantStaticAbility(
            CantBeAttackedBy(GameObjectFilter.Creature),
            EffectTarget.Controller,
            Duration.UntilYourNextTurn,
        )
        selfExile(timeCounters = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb6989fd-05cf-4169-96c0-37c556454b92.jpg?1783943131"
        ruling(
            "2014-02-01",
            "Unless some effect explicitly says otherwise, a creature that can't attack you can still attack " +
                "a planeswalker you control."
        )
        ruling(
            "2013-04-15",
            "Chronomantic Escape can affect creatures that aren't on the battlefield at the time it resolves, " +
                "because it modifies the announcement of an attack, not the creatures on the battlefield. For " +
                "example, if Chronomantic Escape resolves on your turn, then on your opponent's turn they cast a " +
                "creature with haste, that creature can't attack that turn."
        )
    }
}
