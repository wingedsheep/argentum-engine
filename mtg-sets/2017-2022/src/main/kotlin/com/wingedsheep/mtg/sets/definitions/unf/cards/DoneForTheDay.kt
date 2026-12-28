package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoneForTheDay = card("Done for the Day") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, if you control an Employee, a Performer, or a Robot, you may get {TK} or create a Treasure token. If you control all three, you may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val employee = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Employee"))
        val performer = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Performer"))
        val robot = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Robot"))
        interveningIf = Conditions.Any(employee, performer, robot)
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Get a ticket", Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)),
            EffectChoice("Create a Treasure token", Effects.CreateTreasure()),
            EffectChoice("Neither", Effects.Nothing)
        )) then Effects.If(Conditions.All(employee, performer, robot), Effects.PutSticker())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Caroline Gariba"
        flavorText = "Punchy was programmed to do two things: punch tickets and love punching tickets."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0aba0d7c-1e1e-4378-b25b-a531d1937779.jpg?1783920555"
        ruling("2022-10-07", "Done for the Day’s ability will trigger only if you control at least one of the three as your end step begins. If you don’t, the ability won’t trigger at all. If you do, the ability will check again as it tries to resolve. If you control none of the three at that time, the ability won’t resolve and you’ll get nothing. If you still control at least one, you’ll get the ticket or the Treasure (if you want). Then if you control all three, you’ll also have the chance to place a sticker.")
    }
}
