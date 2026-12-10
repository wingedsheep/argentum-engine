package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wound Reflection
 * {5}{B}
 * Enchantment
 * At the beginning of each end step, each opponent loses life equal to the life they lost this
 * turn. (Damage causes loss of life.)
 *
 * The same shape as Archfiend of Despair's trigger: `ForEachPlayer` over the opponents rebinds
 * "you" to the visited opponent, so each loses exactly the life *they* lost this turn. One
 * opponent's loss never feeds another's amount, since each reads only their own tracker. The
 * amount is read as the ability resolves (2020-08-07 rulings), and life gained never nets
 * against it.
 */
val WoundReflection = card("Wound Reflection") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each end step, each opponent loses life equal to the life they " +
        "lost this turn. (Damage causes loss of life.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.LoseLife(DynamicAmounts.lifeLostThisTurn(Player.You), EffectTarget.Controller)
        )
        description = "At the beginning of each end step, each opponent loses life equal to the life " +
            "they lost this turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Terese Nielsen & Ron Spencer"
        flavorText = "The mission of the Nighthearth, Illulia's cult of murderous cinders, is to " +
            "intensify every pain suffered in Shadowmoor."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8cf8332-0ff2-40c5-980a-6f6be690fad0.jpg?1783942750"
        ruling(
            "2020-08-07",
            "Wound Reflection's ability checks only whether life was lost. It doesn't care whether life " +
                "was also gained."
        )
        ruling(
            "2020-08-07",
            "Multiple Wound Reflections each trigger separately. For example, if an opponent lost 1 life, " +
                "the first one's triggered ability to resolve causes them to lose another 1 life. Since " +
                "they've now lost 2 life, the next triggered ability causes them to lose 2 life, and the " +
                "next 4, and so on."
        )
    }
}
