package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dragonsoul Knight
 * {2}{R}
 * Creature — Human Knight
 * 2/2
 * First strike
 * {W}{U}{B}{R}{G}: Until end of turn, this creature becomes a Dragon, gets +5/+3, and gains flying
 * and trample.
 *
 * "Becomes a Dragon" overwrites its creature types (first ruling: no longer a Human or a Knight) —
 * [Effects.SetCreatureSubtypes] in layer 4, the same until-end-of-turn shape as Turn to Frog. The
 * pump and the two keyword grants take the facade default `Duration.EndOfTurn`. Each activation
 * stacks another +5/+3 (third ruling).
 */
val DragonsoulKnight = card("Dragonsoul Knight") {
    manaCost = "{2}{R}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "{W}{U}{B}{R}{G}: Until end of turn, this creature becomes a Dragon, gets +5/+3, and gains " +
        "flying and trample."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{W}{U}{B}{R}{G}")
        effect = Effects.SetCreatureSubtypes(
            subtypes = setOf(Subtype.DRAGON.value),
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn
        ) then
            Effects.ModifyStats(5, 3, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
        description = "Until end of turn, this creature becomes a Dragon, gets +5/+3, and gains " +
            "flying and trample."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Justin Sweet"
        flavorText = "The farther he roamed from Jund and its dragons, the more he felt their essence in himself."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14674d80-2571-4794-863e-247c2e2cfc3e.jpg?1783942480"
        ruling(
            "2009-02-01",
            "When Dragonsoul Knight's activated ability resolves, Dragonsoul Knight will gain flying " +
                "and trample in addition to its other abilities. However, becoming a Dragon will make " +
                "it lose all other creature types. It will no longer be a Human or a Knight.",
        )
        ruling(
            "2009-02-01",
            "You can activate Dragonsoul Knight's ability more than once during a turn. The second " +
                "time it resolves, it will probably have no visible effect other than giving " +
                "Dragonsoul Knight another +5/+3.",
        )
    }
}
