package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KjeldoranHomeGuard = card("Kjeldoran Home Guard") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 6
    oracleText = "At end of combat, if this creature attacked or blocked this combat, put a -0/-1 counter on this " +
        "creature and create a 0/1 white Deserter creature token."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        interveningIf = Conditions.SourceAttackedOrBlockedThisCombat
        effect = Effects.AddCounters(CounterType.MINUS_ZERO_MINUS_ONE, 1, EffectTarget.Self) then
            Effects.CreateToken(
                power = 0, toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Deserter")
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Andi Rusu"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/794d16f9-848f-44ca-8e85-d01a58558077.jpg?1783947202"
        ruling("2008-10-01", "The ability will trigger only if Kjeldoran Home Guard is still on the battlefield at end of combat. If it’s been dealt lethal combat damage and destroyed during that combat (or has left the battlefield during that combat by any other means), its ability won’t trigger and you won’t get a token.")
        ruling("2008-10-01", "You put the Deserter token onto the battlefield even if you can’t put a -0/-1 counter on Kjeldoran Home Guard (because it left the battlefield after its ability triggered but before it resolved, for example).")
    }
}
