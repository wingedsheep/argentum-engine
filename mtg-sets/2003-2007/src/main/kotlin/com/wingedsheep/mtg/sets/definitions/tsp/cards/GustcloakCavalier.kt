package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gustcloak Cavalier
 * {3}{W}{W}
 * Creature — Human Knight
 * 2/2
 * Flanking
 * Whenever this creature attacks, you may tap target creature.
 * Whenever this creature becomes blocked, you may untap this creature and remove it from combat.
 */
val GustcloakCavalier = card("Gustcloak Cavalier") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "Whenever this creature attacks, you may tap target creature.\n" +
        "Whenever this creature becomes blocked, you may untap this creature and remove it from combat."
    power = 2
    toughness = 2

    keywords(Keyword.FLANKING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        optional = true
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.May(
            Effects.Untap(EffectTarget.Self) then Effects.RemoveFromCombat(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Stuart Griffin"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c36a5462-3a21-4d64-af92-b541b425cdf5.jpg?1783943253"
    }
}
