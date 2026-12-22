package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RegenerateInsteadOfDestruction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Knight of the Holy Nimbus
 * {W}{W}
 * Creature — Human Rebel Knight
 * 2/2
 * Flanking
 * If this creature would be destroyed, regenerate it.
 * {2}: This creature can't be regenerated this turn. Only your opponents may activate this ability.
 *
 * Same shape as Clergy of the Holy Nimbus: static regeneration (never spent), switched off for the
 * turn by an ability every player may activate but only an opponent of the controller passes.
 */
val KnightOfTheHolyNimbus = card("Knight of the Holy Nimbus") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "If this creature would be destroyed, regenerate it. (Tap it, remove it from combat, and heal all damage on it.)\n" +
        "{2}: This creature can't be regenerated this turn. Only your opponents may activate this ability."

    keywords(Keyword.FLANKING)

    replacementEffect(RegenerateInsteadOfDestruction())

    activatedAbility {
        cost = Costs.Mana("{2}")
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.AnyPlayerMay,
                ActivationRestriction.OnlyIfCondition(
                    Conditions.SourceMatches(GameObjectFilter.Any.opponentControls())
                )
            )
        )
        effect = Effects.CantBeRegenerated(EffectTarget.Self)
        description = "{2}: This creature can't be regenerated this turn. Only your opponents may activate this ability."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fdeb716-4632-4895-b771-0ebd59c868d5.jpg?1783943253"
        ruling(
            "2021-03-19",
            "After the last ability resolves, regeneration shields don't apply if Knight of the Holy Nimbus " +
                "would be destroyed for the remainder of the turn. This includes its own effect as well as " +
                "regeneration shields from other sources."
        )
    }
}
