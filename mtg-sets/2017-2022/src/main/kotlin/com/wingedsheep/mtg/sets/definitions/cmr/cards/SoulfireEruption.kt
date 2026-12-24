package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulfireEruption = card("Soulfire Eruption") {
    manaCost = "{6}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose any number of target creatures, planeswalkers, and/or players. For each of them, exile the " +
        "top card of your library, then Soulfire Eruption deals damage equal to that card's mana value to " +
        "that permanent or player. You may play the exiled cards until the end of your next turn."

    spell {
        target(AnyTarget(unlimited = true))
        effect = Effects.ForEachTarget(Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE))
            run(Effects.DealDamage(DynamicAmounts.manaValueOf(exiled), EffectTarget.ContextTarget(0)))
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.UntilEndOfNextTurn))
        })
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "201"
        artist = "Andrey Kuzinskiy"
        flavorText = "Forsake flesh. Choose fire."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2def4384-7175-4a26-a5a0-8f2c5b5ad71c.jpg?1783928807"
        ruling("2020-11-10", "As Soulfire Eruption resolves, if you have chosen multiple targets (and we really hope you have), those targets will be handled one at a time in turn order. Start with targets that are either the player whose turn it is (probably you) or permanents that player controls. You choose the relative order of targets within that group. For whichever target you select first, exile the top card of your library, then Soulfire Eruption deals damage to that target. Repeat this process for each subsequent target in the group. After that group is done, move on to targets that are either the next player in turn order or permanents they control. Again, you choose the relative order of targets in that group. Repeat the whole process for each other player.")
        ruling("2020-11-10", "If you're playing with the top card of your library revealed (perhaps because of Courser of Kruphix), you'll see the new top card of your library after each time a card is exiled while Soulfire Eruption's ability is resolving. Notably, you'll see which card is on top of your library before selecting from among the targets in each group. For example: in a three-player game, you're playing with the top card of your library revealed and you cast Soulfire Eruption targeting your two opponents and a creature controlled by the last opponent in turn order. You exile the top card of your library and Soulfire Eruption deals damage to the first opponent. You'll see the new top card of your library before selecting whether the next target will be the last opponent or the creature they control.")
        ruling("2020-11-10", "Soulfire Eruption doesn't change when you can play the exiled cards. For example, if you exile a sorcery card, you can cast it only during your main phase. If you exile a land card, you can play it only during your main phase and only if you have an available land play remaining.")
        ruling("2020-11-10", "Playing an exiled card causes it to leave exile. Soulfire Eruption won't let you play it multiple times, even if the card later returns to exile somehow.")
        ruling("2020-11-10", "Nothing can happen in between the damage being dealt to each target, and no player can choose to take actions. Any abilities that trigger while Soulfire Eruption is resolving go on the stack after Soulfire Eruption finishes resolving.")
    }
}
