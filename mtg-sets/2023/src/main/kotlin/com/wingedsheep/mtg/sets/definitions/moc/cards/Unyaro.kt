package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Unyaro = card("Unyaro") {
    colorIdentity = ""
    typeLine = "Plane — Zhalfir"
    oracleText = "At the beginning of your end step, if you planeswalked to Unyaro this turn, untap all creatures. They phase out until a player planeswalks. (Treat them and anything attached to them as though they didn't exist.)\nWhenever chaos ensues, create two 2/2 white and blue Knight creature tokens with vigilance."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.SourceEnteredThisTurn
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            run(Effects.TapCollection(creatures, tap = false))
            run(Effects.ForEachInCollection(creatures, Effects.PhaseOutUntilLeaves(EffectTarget.IterationEntity)))
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            2, 2, setOf(Color.WHITE, Color.BLUE), setOf("Knight"), setOf(Keyword.VIGILANCE), count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/8/8/88439bfc-8942-473b-9e4f-863017788476.jpg?1783916669"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Robin Olausson"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6ef8454d-1aac-4907-91cf-535ea679042c.jpg?1783917264"
        ruling("2023-04-14", "Any one-shot effects that are waiting “until [this] leaves the battlefield,” such as that of Banisher Priest, won’t happen when a permanent phases out.")
        ruling("2023-04-14", "Each Aura and Equipment attached to a permanent that’s phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
        ruling("2023-04-14", "Any continuous effects with a “for as long as” duration, such as that of Tide Shaper, ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2023-04-14", "Phasing out doesn’t cause any “leaves the battlefield” abilities to trigger. Similarly, phasing in won’t cause any “enters the battlefield” abilities to trigger.")
        ruling("2023-04-14", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-04-14", "While a permanent is phased out, it’s treated as though it doesn't exist. It can’t be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can’t trigger, it can’t attack or block, and so on.")
        ruling("2023-04-14", "A creature phased out by Unyaro doesn’t phase in during its controller’s untap step as normal.")
    }
}
