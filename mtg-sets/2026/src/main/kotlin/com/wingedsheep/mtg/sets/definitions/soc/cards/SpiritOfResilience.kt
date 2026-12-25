package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpiritOfResilience = card("Spirit of Resilience") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever one or more cards leave your graveyard, put a +1/+1 counter on this creature, then you " +
        "may have this creature become a copy of an artifact or creature card from among those cards until " +
        "end of turn."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).leaveYourGraveyard()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.Pipeline {
            val copy = chooseUpTo(
                1, from = triggerCaptured, filter = GameObjectFilter.CreatureOrArtifact,
                prompt = "Choose an artifact or creature card to copy until end of turn"
            )
            ifNotEmpty(copy) {
                run(Effects.EachPermanentBecomesCopyOfTarget(
                    target = copy.asTarget,
                    affected = EffectTarget.Self,
                    duration = Duration.EndOfTurn,
                    sourceRead = CopySourceRead.CARD
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "David Álvarez"
        flavorText = "\"We've all been broken and had to put ourselves back together with the pieces that were left.\"\n—Kequia Akosa"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60584e5b-4138-405b-bd02-612cf175184e.jpg?1783903856"
        ruling("2026-03-20", "When Spirit of Resilience becomes a copy of the chosen card, it's neither entering nor leaving the battlefield. Any enters abilities or leaves-the-battlefield abilities won't trigger.")
        ruling("2026-03-20", "If multiple cards leave your graveyard at the same time, Spirit of Resilience's ability will trigger only once.")
        ruling("2026-03-20", "If the copied card has {X} in its mana cost, X is 0.")
        ruling("2026-03-20", "Spirit of Resilience copies exactly what was printed on the original card and nothing else. It doesn't copy any information about the object the card was before it was put into your graveyard.")
    }
}
