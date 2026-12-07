package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Turntimber Ranger
 * {3}{G}{G}
 * Creature — Elf Scout Ranger Ally
 * 2/2
 * Whenever this creature or another Ally you control enters, you may create a 2/2 green Wolf
 * creature token. If you do, put a +1/+1 counter on this creature.
 *
 * The rally trigger is the ZEN Allies' ANY-bound enters trigger over Allies you control (Kazandu
 * Blademaster), so this creature's own arrival fires it too. "You may" is the builder's
 * `optional = true`; "If you do" gates the counter on a Wolf actually having been created —
 * [Effects.IfYouDo] over the token, judged by the [CREATED_TOKENS] collection the token
 * executor publishes (Springheart Nantuko's criterion).
 */
val TurntimberRanger = card("Turntimber Ranger") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Scout Ranger Ally"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature or another Ally you control enters, you may create a 2/2 green Wolf " +
        "creature token. If you do, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.IfYouDo(
            action = Effects.CreateToken(
                power = 2,
                toughness = 2,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Wolf"),
                imageUri = "https://cards.scryfall.io/normal/front/d/c/dcc9e4b4-c0fb-4627-92cf-69544e0c875d.jpg?1783942176"
            ),
            then = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            successCriterion = SuccessCriterion.CollectionNonEmpty(CREATED_TOKENS)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "191"
        artist = "Wayne Reynolds"
        flavorText = "The lone wolf dies alone."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a24bba56-3256-489b-82a2-22748388e110.jpg?1783942129"
    }
}
