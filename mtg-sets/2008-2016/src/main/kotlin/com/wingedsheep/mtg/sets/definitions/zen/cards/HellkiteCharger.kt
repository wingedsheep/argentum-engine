package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hellkite Charger — Zendikar #131 (canonical printing)
 * {4}{R}{R} · Creature — Dragon · Rare · 5/5
 *
 * Flying, haste
 * Whenever this creature attacks, you may pay {5}{R}{R}. If you do, untap all attacking creatures
 * and after this phase, there is an additional combat phase.
 *
 * The payment is decided as the trigger resolves ([Effects.MayPay]), and the trigger has no
 * "first time each turn" gate, so it fires again on every additional combat it attacks in.
 */
val HellkiteCharger = card("Hellkite Charger") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "Whenever this creature attacks, you may pay {5}{R}{R}. If you do, untap all attacking " +
        "creatures and after this phase, there is an additional combat phase."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{5}{R}{R}"),
            then = Effects.ForEachInGroup(
                GroupFilter.AttackingCreatures,
                Effects.Untap(EffectTarget.IterationEntity)
            ) then Effects.AddCombatPhase
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e70c645d-d170-4a91-a6bb-0175ec900e93.jpg?1783942144"
        ruling("2009-10-01", "You decide whether to pay {5}{R}{R} as Hellkite Charger's ability resolves.")
        ruling(
            "2009-10-01",
            "If you pay {5}{R}{R}, the new combat phase immediately follows the current combat phase. " +
                "There is no main phase in between."
        )
        ruling(
            "2009-10-01",
            "Hellkite Charger's ability may trigger multiple times in the same turn, since its own ability " +
                "gives it multiple chances to attack. Each time it resolves, you may create an additional combat phase."
        )
        ruling(
            "2009-10-01",
            "If two Hellkite Chargers attack at the same time, both of their abilities trigger. If you pay " +
                "{5}{R}{R} for each, two new combat phases will be created. However, all attacking creatures " +
                "untap as those abilities resolve, not as the combat phases start. Any creature that attacks " +
                "in the second combat phase will remain tapped during the third combat phase."
        )
    }
}
