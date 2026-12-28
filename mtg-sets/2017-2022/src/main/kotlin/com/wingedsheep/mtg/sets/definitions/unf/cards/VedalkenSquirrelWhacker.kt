package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ModifyDieRoll
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VedalkenSquirrelWhacker = card("Vedalken Squirrel-Whacker") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Guest"
    oracleText = "As this creature enters, roll a six-sided die twice. Its base power becomes the first result and its base toughness becomes the second result.\n" +
        "If you would roll one or more six-sided dice, instead roll them and you may exchange one result with this creature's base power or base toughness."

    // The printed stars are undefined off the battlefield. Entry sets both base values.
    dynamicStats(DynamicAmounts.fixed(0))

    replacementEffect(OnEnterRun(Effects.Pipeline {
        val powerRoll = rollDiceResult()
        val toughnessRoll = rollDiceResult()
        run(Effects.SetBasePowerAndToughness(
            powerRoll.amount, toughnessRoll.amount, EffectTarget.Self, Duration.Permanent
        ))
    }))

    staticAbility {
        ability = ModifyDieRoll(DieAdjustment.EXCHANGE, sides = 6)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Vladimir Krisetskiy"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bdc091b-c528-4058-ae10-d9b209d5cee8.jpg?1783920587"
        ruling("2022-10-07", "The two die rolls to set initial base power and toughness are separate and sequential. If you want to reroll the first die, you must do so before you roll the second die.")
        ruling("2022-10-07", "Vedalken Squirrel-Whacker's second ability functions only while Vedalken Squirrel-Whacker is on the battlefield. Specially, the second ability can't affect rolls of the first ability.")
        ruling("2022-10-07", "If Vedalken Squirrel-Whacker's base power or toughness changes through some other means, it is possible to exchange a die roll so that it has a result that would normally not be possible for that die, such as, on a six-sided die, a result of 9, or 42, or -3. These are all perfectly reasonable results on a six-sided die.")
        ruling("2022-10-07", "After rolling one or more six-sided dice and seeing the results, you decide whether you want to make the exchange. You may exchange one result at most, no matter how many dice you rolled. For example, say Vedalken Squirrel-Whacker is a 2/5 and you roll a 3. You could make Vedalken Squirrel-Whacker a 3/5 and change the die roll result to 2, make it a 2/3 and change the die roll result to 5, or leave everything how it was.")
    }
}
