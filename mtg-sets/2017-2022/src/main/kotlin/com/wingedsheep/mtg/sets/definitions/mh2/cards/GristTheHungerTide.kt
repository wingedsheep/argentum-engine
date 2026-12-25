package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GristTheHungerTide = card("Grist, the Hunger Tide") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Planeswalker — Grist"
    oracleText = "As long as Grist isn't on the battlefield, it's a 1/1 Insect creature in addition to its other " +
        "types.\n" +
        "+1: Create a 1/1 black and green Insect creature token, then mill a card. If an Insect card was " +
        "milled this way, put a loyalty counter on Grist and repeat this process.\n" +
        "−2: You may sacrifice a creature. When you do, destroy target creature or planeswalker.\n" +
        "−5: Each opponent loses life equal to the number of creature cards in your graveyard."

    outsideBattlefieldCreature("Insect", 1, 1)

    startingLoyalty = 3

    loyaltyAbility(1) {
        effect = Effects.Pipeline {
            repeatProcess {
                run(Effects.CreateToken(
                    power = 1, toughness = 1,
                    colors = setOf(Color.BLACK, Color.GREEN),
                    creatureTypes = setOf("Insect"),
                    imageUri = "https://cards.scryfall.io/normal/front/0/3/03ce1033-ce07-40ef-9315-beb759af9465.jpg?1783926587"
                ))
                val milled = mill(1)
                val insect = whenMatches(milled, GameObjectFilter.Any.withSubtype("Insect"))
                run(Effects.If(insect, Effects.AddCounters(CounterType.LOYALTY, 1, EffectTarget.Self)))
                RepeatCondition.WhileCondition(insect)
            }
        }
    }

    loyaltyAbility(-2) {
        effect = Effects.ReflexiveTrigger(action = Effects.SacrificeOwn(GameObjectFilter.Creature)) {
            val victim = target(Targets.CreatureOrPlaneswalker)
            effect = Effects.Destroy(victim)
        }
    }

    loyaltyAbility(-5) {
        effect = Effects.LoseLife(
            DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature).count(),
            EffectTarget.PlayerRef(Player.EachOpponent),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "202"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69af2825-18c2-4463-b6ba-42eaa070ccc1.jpg?1783926814"
        ruling("2021-06-18", "Count the number of creature cards in your graveyard as the third loyalty ability resolves to determine how much life each opponent loses. If Grist is in your graveyard at this time, it'll be a creature card and will contribute to the count.")
        ruling("2021-06-18", "Grist's second loyalty ability doesn't require a target. If you choose to sacrifice a creature as it resolves, the reflexive triggered ability triggers and you'll choose a target creature or planeswalker to destroy. This will happen even if Grist isn't on the battlefield when the loyalty ability resolves.")
        ruling("2021-06-18", "Grist, the Hunger Tide can be your commander as its first ability works before the game begins during deck construction.")
        ruling("2021-06-18", "Anywhere but on the battlefield, Grist is a Legendary Planeswalker Creature — Grist Insect. Once it enters the battlefield, it is no longer a creature and is just a planeswalker. Anything that could search for or affect a creature or planeswalker card in zones other than the battlefield could affect Grist. For example, you could put it onto the battlefield with Chord of Calling, it could be countered by Essence Scatter (but not by Negate), and opponents couldn't make you discard it with Duress.")
        ruling("2021-06-18", "If Grist is no longer on the battlefield as its first loyalty ability resolves, you will still create a 1/1 black and green Insect creature token and mill a card. If an Insect card is milled this way, you won't be able to put a loyalty counter on Grist, but you will still repeat the process. More mill for the Grist, as it were.")
    }
}
